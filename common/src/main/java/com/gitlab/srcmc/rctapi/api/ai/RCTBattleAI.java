/*
 * This file is part of Radical Cobblemon Trainers API.
 * Copyright (c) 2025, HDainester, All rights reserved.
 *
 * Radical Cobblemon Trainers API is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Radical Cobblemon Trainers API is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public License for
 * more details.
 *
 * You should have received a copy of the GNU Lesser General Public License along
 * with Radical Cobblemon Trainers API. If not, see <http://www.gnu.org/licenses/lgpl>.
 */
package com.gitlab.srcmc.rctapi.api.ai;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import com.cobblemon.mod.common.battles.*;
import com.cobblemon.mod.common.battles.ShowdownMoveset.Gimmick;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.item.battle.BagItem;
import com.cobblemon.mod.common.item.interactive.PotionType;
import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.ai.config.RCTBattleAIConfig;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleEffects;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleStates;
import com.gitlab.srcmc.rctapi.api.ai.utils.Debug;
import com.gitlab.srcmc.rctapi.api.ai.utils.MoveType;
import com.gitlab.srcmc.rctapi.api.ai.utils.PokeMath;
import com.gitlab.srcmc.rctapi.api.ai.utils.ResponseBuilder;
import com.gitlab.srcmc.rctapi.api.ai.utils.TypeChart;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleEffects.Custom;
import com.gitlab.srcmc.rctapi.api.ai.utils.ResponseBuilder.Choice;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;

import java.util.Random;

import org.jetbrains.annotations.NotNull;

public class RCTBattleAI implements BattleAI {
    private double moveBias;
    private double statusMoveBias;
    private double switchBias;
    private double itemBias;
    private double maxSelectMargin;
    private Random rng = new Random();

    public RCTBattleAI() {
        this(new RCTBattleAIConfig.Builder().build());
    }

    public RCTBattleAI(@NotNull RCTBattleAIConfig config) {
        this.moveBias = config.moveBias();
        this.statusMoveBias = config.statusMoveBias();
        this.switchBias = config.switchBias();
        this.itemBias = config.itemBias();
        this.maxSelectMargin = config.maxSelectMargin();
    }

    @Override
    public ShowdownActionResponse choose(ActiveBattlePokemon pkmn, PokemonBattle battle, BattleSide aiSide, ShowdownMoveset moveset, boolean forceSwitch) {
        Debug.log(1, () -> ModCommon.LOG.info(String.format(
            "[REQUEST for %s]: noCancel: %b, wait: %b, must: %b, fitForced: %b, sending: %d, responses: %d, active: %d, forceSwitch: [%s ]",
            pkmn.getActor().getName().getString(),
            pkmn.getActor().getRequest().getNoCancel(),
            pkmn.getActor().getRequest().getWait(),
            pkmn.getActor().getMustChoose(),
            pkmn.getActor().canFitForcedAction(),
            pkmn.getActor().getStillSendingOutCount(),
            pkmn.getActor().getResponses() != null ? pkmn.getActor().getResponses().size() : 0,
            pkmn.getActor().getRequest().getActive() != null ? pkmn.getActor().getRequest().getActive().size() : 0,
            pkmn.getActor().getRequest().getForceSwitch() != null ? pkmn.getActor().getRequest().getForceSwitch().stream().map(String::valueOf).reduce("", (a, b) -> a + " " + b) : ""
        )));

        Debug.log(2, () -> {
            if(pkmn.isAlive()) {
                BattleEffects.dump(pkmn.getBattlePokemon());
                pkmn.getActor().getSide().getOppositeSide().getActivePokemon()
                    .stream().filter(p -> p.isAlive())
                    .map(p -> p.getBattlePokemon())
                    .forEach(BattleEffects::dump);
            }
        });

        if(pkmn.hasPokemon() && moveset != null) {
            if(RCTApi.getInstances()
                .map(rct -> rct.getValue().getTrainerRegistry().getByOT(pkmn.getBattlePokemon().getEffectedPokemon()))
                .filter(t -> t != null && t instanceof TrainerNPC).findFirst().orElse(null) instanceof TrainerNPC trainer)
            {
                var battleState = BattleStates.get(pkmn.getBattle());
                var actorState = battleState.getActorState(pkmn.getActor());
                var pkmnState = battleState.getPokemonState(pkmn.getBattlePokemon());
                var gimmicks = trainer.getGimmicks().of(pkmn.getBattlePokemon().getOriginalPokemon());

                moveset.setCanDynamax(ModCommon.modLoader().isLoaded("mega_showdown")
                    && gimmicks.dynamax()
                    && !actorState.hasGimmick(Gimmick.DYNAMAX.getId())
                    && !pkmnState.has(Custom.MEGA)
                    && !pkmnState.has(Custom.TERA)
                    && !moveset.getCanUltraBurst()
                    && !moveset.getCanMegaEvo()
                    && moveset.getCanZMove() == null);

                moveset.setCanTerastallize(gimmicks.tera() != null
                    && !actorState.hasGimmick(Gimmick.TERASTALLIZATION.getId())
                    && !actorState.hasGimmick(Gimmick.MEGA_EVOLUTION.getId())
                    && !pkmnState.has(Custom.MEGA)
                    && !pkmnState.has(Custom.ZMOVE)
                    && !pkmnState.has(Custom.DYNAMAX)
                    && !moveset.getCanDynamax()
                    && !moveset.getCanUltraBurst()
                    && !moveset.getCanMegaEvo()
                    && moveset.getCanZMove() == null ? gimmicks.tera() : null);

                if(!moveset.getCanDynamax()) {
                    moveset.setMaxMoves(null); // TODO: could this cause issues if transformation would be possible later?
                }
            }
        }

        var builder = ResponseBuilder
            .create(pkmn, moveset, forceSwitch)
            .margin(this.rng.nextDouble(this.maxSelectMargin))
            .random(this.rng);

        builder.suggestMoves(candidates -> candidates
            .filter(pair -> !(pair.second instanceof ActiveBattlePokemon targetPkmn) || targetPkmn.isAlive())
            .map(pair -> {
                if(pair.second instanceof ActiveBattlePokemon targetPkmn) {
                    return new Choice<>(String.format("MOVE %s -> %s", pair.first.id, targetPkmn.getBattlePokemon().getName().getString()), pair, 1.0 - evalMove(pkmn.getBattlePokemon(), targetPkmn.getBattlePokemon(), pair.first));
                }

                // non or multi-target move
                return new Choice<>(String.format("MOVE %s -> <multi/none>", pair.first.id), pair, 1.0 - evalMove(pkmn.getBattlePokemon(), null, pair.first));
            }));

        builder.suggestItems(candidates -> candidates
            .map(pair -> new Choice<>(String.format("ITEM %s -> %s", pair.first.getItemName(), pair.second.getName().getString()), pair, 1.0 - evalItem(pair.first, pair.second))));

        if(forceSwitch || !pkmn.hasPokemon() || !BattleEffects.Pokemon.State.trapped(pkmn.getBattlePokemon())) {
            builder.suggestSwitches(candidates -> candidates
                .map(bp -> new Choice<>(String.format("SWITCH %s -> %s", pkmn.isAlive() ? pkmn.getBattlePokemon().getName().getString() : "<dead>", bp.getName().getString()), bp, 1.0 - evalSwitch(pkmn, bp))));
        }

        return builder.response();
    }

    private double evalMove(BattlePokemon from, BattlePokemon to, InBattleMove move) {
        var mt = MoveType.of(move);

        if(to == null) {
            var all = (mt == MoveType.HEAL || mt == MoveType.CURE || mt == MoveType.BUFF)
                ? from.getActor().getSide().getActivePokemon()
                : from.getActor().getSide().getOppositeSide().getActivePokemon();

            return all.stream()
                .filter(ActiveBattlePokemon::hasPokemon)
                .map(pkmn -> evalMove(from, pkmn.getBattlePokemon(), move))
                .max(Double::compare).orElse(0.0);
        }

        var ally = from.actor.getSide().equals(to.actor.getSide());
        double e, h;

        switch(mt) {
            case HEAL:
                // TODO: check healblock
                e = ally ? Math.max(this.rngSin()*this.maxSelectMargin, 1.0 - to.getHealth()/(double)to.getMaxHealth())*this.statusMoveBias : 0;
                break;
            case CURE:
                e = ally ? (BattleEffects.Pokemon.Status.any(to) ? this.rngSin() : this.rngSin()*this.maxSelectMargin)*this.statusMoveBias : 0;
                break;
            case BUFF:
                e = ally ? this.rngSin()*Math.min(1.0, 1.0 - BattleEffects.Pokemon.Boost.avg(to)*5)*this.statusMoveBias : 0;
                h = from.getHealth()/(double)from.getMaxHealth();
                e *= h * h;
                break;
            case MALUS:
                e = !ally ? this.rngSin()*Math.min(1.0, 1.0 + BattleEffects.Pokemon.Boost.avg(to)*5)*this.statusMoveBias : 0;
                h = to.getHealth()/(double)to.getMaxHealth();
                e *= h * h;
                break;
            case STATUS:
                e = !ally ? ((!BattleEffects.Pokemon.Status.any(to) && !BattleEffects.Pokemon.Volatile.any(to)) ? this.rngSin() : this.rngSin()*this.maxSelectMargin)*this.statusMoveBias : 0;
                break;
            case DAMAGE:
                var dmg = Math.min(to.getHealth(), PokeMath.damage(from, to, move))/(double)to.getHealth();
                e = !ally ? (dmg > 0 ? Math.max(this.rngSin()*this.maxSelectMargin, dmg)*this.moveBias : 0) : 0;
                break;
            default:
                e = this.rng.nextDouble();
                break;
        }

        return e == 0 ? -1.0 : MoveType.eval(from, to, move.id) * e;
    }

    private double evalItem(BagItem item, BattlePokemon to) {
        if(item instanceof PotionType potion) {
            var amount = potion == PotionType.POTION ? Math.min(20, to.getMaxHealth())
                : potion == PotionType.SUPER_POTION ? Math.min(50, to.getMaxHealth())
                : potion == PotionType.HYPER_POTION ? Math.min(200, to.getMaxHealth())
                : potion == PotionType.MAX_POTION ? to.getMaxHealth()
                : potion == PotionType.FULL_RESTORE ? to.getMaxHealth() : 0;

            var estHeal = (Math.min(to.getMaxHealth(), to.getHealth() + amount) - to.getHealth())/(double)amount;
            return Math.min(1.0, (amount/(double)to.getMaxHealth()) * (1.0 - to.getHealth()/(double)to.getMaxHealth())*Math.min(1.0, estHeal * (to.isSentOut() ? 1 : 0.75) * (BattleEffects.Pokemon.Status.any(to) && potion.getCuresStatus() ? 1.25 : 1)) * this.itemBias);
        }

        return 0;
    }

    private double evalSwitch(ActiveBattlePokemon from, BattlePokemon to) {
        // stat boosts
        var fboost = 1.0 - 0.5 * (from.hasPokemon() ? BattleEffects.Pokemon.Boost.avg(from.getBattlePokemon()) : 0);

        // status effects
        var fStat = from.hasPokemon() && (BattleEffects.Pokemon.Status.any(from.getBattlePokemon()) || BattleEffects.Pokemon.Volatile.any(from.getBattlePokemon())) ? 1.25 : 1.0;
        var tStat = BattleEffects.Pokemon.Status.any(to) ? 0.75 : 1.0;

        // double[] d = { (thRel > 0 ? thRel < fhRel ? (1.0 + thRel - fhRel)/4.0 : thRel - fhRel : 0.0) * fStat * tStat * fboost};
        double[] d = { fStat * tStat * fboost};
        
        var fromEP = from.hasPokemon() ? BattleStates.getTransformationOrEffected(from.getBattlePokemon()) : null;
        var toEP = BattleStates.getTransformationOrEffected(to);
        
        // (s)atk/(s)def and type effectiveness
        var atkFrom = fromEP != null ? fromEP.getAttack() : 0;
        var spaFrom = fromEP != null ? fromEP.getSpecialAttack() : 0;
        var defFrom = fromEP != null ? fromEP.getAttack() : 0;
        var spdFrom = fromEP != null ? fromEP.getSpecialAttack() : 0;
        var atkTo = toEP.getAttack();
        var spaTo = toEP.getSpecialAttack();
        var defTo = toEP.getAttack();
        var spdTo = toEP.getSpecialAttack();

        to.getActor().getSide().getOppositeSide().getActivePokemon().stream().filter(ActiveBattlePokemon::hasPokemon).forEach(pkmn -> {
            var atkOpp = BattleStates.getTransformationOrEffected(pkmn.getBattlePokemon()).getAttack();
            var spaOpp = BattleStates.getTransformationOrEffected(pkmn.getBattlePokemon()).getSpecialAttack();
            var defOpp = BattleStates.getTransformationOrEffected(pkmn.getBattlePokemon()).getAttack();
            var spdOpp = BattleStates.getTransformationOrEffected(pkmn.getBattlePokemon()).getSpecialAttack();
            
            var fe1 = from.hasPokemon() ? TypeChart.getEffectiveness(from.getBattlePokemon(), pkmn.getBattlePokemon()) : 0;
            var fe2 = from.hasPokemon() ? TypeChart.getEffectiveness(pkmn.getBattlePokemon(), from.getBattlePokemon()) : 4;
            var f1 = atkFrom > 0 ? defOpp/(double)atkFrom : 1;
            var f2 = spaFrom > 0 ? spdOpp/(double)spaFrom : 1;
            var f3 = defFrom > 0 ? atkOpp/(double)defFrom : 1;
            var f4 = spdFrom > 0 ? spaOpp/(double)spdFrom : 1;
            var f5 = fe1 > 0 ? 1/fe1 : 1;
            var f6 = fe2 > 0 ? fe2/4 : 1/2.0;

            var te1 = TypeChart.getEffectiveness(to, pkmn.getBattlePokemon());
            var te2 = TypeChart.getEffectiveness(pkmn.getBattlePokemon(), to);
            var t1 = defOpp > 0 ? atkTo/(double)defOpp : 2;
            var t2 = spdOpp > 0 ? spaTo/(double)spdOpp : 2;
            var t3 = atkOpp > 0 ? defTo/(double)atkOpp : 2;
            var t4 = spaOpp > 0 ? spdTo/(double)spaOpp : 2;
            var t5 = te1 > 0 ? te2/4 : 1/2.0;
            var t6 = te2 > 0 ? 1/te2 : 2;

            d[0] *= f1 * f2 * f3 * f4 * f5 * f6 * t1 * t2 * t3 * t4 * t5 * t6;
        });


        // health (TODO: factor current health, speed, etc.)
        // var fhCur = (double)(from.hasPokemon() ? from.getBattlePokemon().getHealth() : 0);
        // var fhMax = (double)(from.hasPokemon() ? from.getBattlePokemon().getMaxHealth() : 1);
        // var fhRel = fhCur/fhMax;
        var thRel = to.getHealth()/(double)to.getMaxHealth();
        d[0] *= thRel < 1.0 ? this.rng.nextDouble(thRel, 1.0) : 1.0;

        return Math.min(1, d[0]) * this.switchBias * ((from.hasPokemon() && BattleStates.get(from.getBattle()).getPokemonState(from.getBattlePokemon()).has(BattleEffects.Custom.DYNAMAX)) ? 0.25: 1.0);
    }

    private double rngSin() {
        return org.joml.Math.sin(this.rng.nextDouble() * (org.joml.Math.PI/2));
    }
}
