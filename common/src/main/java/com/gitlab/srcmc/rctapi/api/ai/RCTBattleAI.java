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
import com.cobblemon.mod.common.api.moves.Moves;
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
import com.gitlab.srcmc.rctapi.api.util.collection.WeightedCollection;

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
                e = ally ? Math.max(rngSin() * this.maxSelectMargin, 1.0 - to.getHealth()/(double)to.getMaxHealth()) * this.statusMoveBias : 0;
                break;
            case CURE:
                e = ally ? (BattleEffects.Pokemon.Status.any(to) ? rngSin() : rngSin() * this.maxSelectMargin) * this.statusMoveBias : 0;
                break;
            case BUFF:
                e = ally ? (1.0 - rngSin()) * Math.min(1.0, Math.max(0.0, rngSin() - BattleEffects.Pokemon.Boost.avg(to) * 5)) * this.statusMoveBias : 0;
                ModCommon.LOG.info(String.format("[BUFF MOVE %s, %s -> %s]: boosts: %.2f, e: %.2f", move.id, from.getName().getString(), to.getName().getString(), BattleEffects.Pokemon.Boost.avg(to) * 5, e));

                h = from.getHealth()/(double)from.getMaxHealth();
                e *= h * h;
                break;
            case MALUS:
                e = !ally ? (1.0 - rngSin()) * Math.min(1.0, Math.max(0.0, rngSin() + BattleEffects.Pokemon.Boost.avg(to) * 5)) * this.statusMoveBias : 0;
                ModCommon.LOG.info(String.format("[MALUS MOVE %s, %s -> %s]: boosts: %.2f, e: %.2f", move.id, from.getName().getString(), to.getName().getString(), BattleEffects.Pokemon.Boost.avg(to) * 5, e));

                h = to.getHealth()/(double)to.getMaxHealth();
                e *= h * h;
                break;
            case STATUS:
                e = !ally ? ((!BattleEffects.Pokemon.Status.any(to) && !BattleEffects.Pokemon.Volatile.any(to)) ? (1.0 - rngSin()) : rngSin()*this.maxSelectMargin)*this.statusMoveBias : 0;

                // lower rating if status moves are used subsequently
                var used = BattleStates.get(from.getActor().getBattle()).getPokemonState(from).age(Custom.USED_STATUS);
                var targets = ally ? from.getActor().getActivePokemon().size() : to.getActor().getActivePokemon().size();
                var r = (1.0 - Math.min(1.0, used / (double)targets) * rngSin());
                ModCommon.LOG.info(String.format("[STATUS MOVE %s, %s -> %s]: used: %d, targets: %d, r: %.2f", move.id, from.getName().getString(), to.getName().getString(), used, targets, r));
                e *= r;
                break;
            case DAMAGE:
                var dmg = Math.min(to.getHealth(), PokeMath.damage(from, to, move)) / (double)to.getHealth();
                e = !ally ? Math.min(1.0, dmg + (1.0 - rngSin()) * this.maxSelectMargin) * this.moveBias : 0;
                break;
            default:
                e = this.rng.nextDouble();
                break;
        }

        // lower rating with less health unless faster than opponent (or move is priority move)
        var fromEP = BattleStates.getTransformationOrEffected(from);
        var toEp = BattleStates.getTransformationOrEffected(to);
        var health = from.getHealth() / (double)from.getMaxHealth();
        var mvtmp = Moves.getByName(move.id);
        var faster = ally || fromEP.getSpeed() >= toEp.getSpeed() || (mvtmp != null && mvtmp.getPriority() > 0);
        var speedFactor = faster ? 1.0 : rngRange(health, 1.0, true);
        return e == 0 ? -1.0 : MoveType.eval(from, to, move.id) * MoveType.eval(from, to, mt) * speedFactor * e;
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

    private static final int DELTA_TYPE_EFFECTIVENESS_WEIGHT = 30;
    private static final int DELTA_LEVEL_DIFF_WEIGHT = 15;
    private static final int DELTA_STATUS_WEIGHT = 10;

    private static final int STATUS_CONDITION_WEIGHT = 6;
    private static final int STAT_BOOSTS_WEIGHT = 6;
    private static final int STATS_WEIGHT = 12;
    private static final int HEALTH_WEIGHT = 6;

    private static final double MAX_TYPE_EFFECTIVENESS = 2.5;
    private static final double LEVEL_DIFF_FACTOR = 4.0;
    private static final double DMAX_FACTOR = 0.25;
    private static final double RATING_EXP = 1.5;

    private double evalSwitch(ActiveBattlePokemon from, BattlePokemon to) {
        // normalized values
        var std = new WeightedCollection<Double>(); // stats and status delta
        var ted = new WeightedCollection<Double>(); // type effectiveness delta
        var ldd = new WeightedCollection<Double>(); // level diff delta
        
        // stat boosts
        std.add(0.5 - (from.hasPokemon() ? rngSin() * 0.5 * BattleEffects.Pokemon.Boost.avg(from.getBattlePokemon()) : 0), STAT_BOOSTS_WEIGHT);

        // status effects from
        std.add((0.5 - this.maxSelectMargin) + 2 * rngSin() * this.maxSelectMargin, from.hasPokemon() && (BattleEffects.Pokemon.Status.any(from.getBattlePokemon()) || BattleEffects.Pokemon.Volatile.any(from.getBattlePokemon())) ? STATUS_CONDITION_WEIGHT : 0);
        
        // status effects to
        std.add(rngSin() * this.maxSelectMargin, BattleEffects.Pokemon.Status.any(to) ? STATUS_CONDITION_WEIGHT : 0);
        
        // (s)atk/(s)def and type effectiveness
        var fromEP = from.hasPokemon() ? BattleStates.getTransformationOrEffected(from.getBattlePokemon()) : null;
        var toEP = BattleStates.getTransformationOrEffected(to);
        
        var atkFrom = fromEP != null ? fromEP.getAttack() : 0;
        var spaFrom = fromEP != null ? fromEP.getSpecialAttack() : 0;
        var defFrom = fromEP != null ? fromEP.getAttack() : 0;
        var spdFrom = fromEP != null ? fromEP.getSpecialAttack() : 0;
        var atkTo = toEP.getAttack();
        var spaTo = toEP.getSpecialAttack();
        var defTo = toEP.getAttack();
        var spdTo = toEP.getSpecialAttack();

        to.getActor().getSide().getOppositeSide().getActivePokemon().stream().filter(ActiveBattlePokemon::hasPokemon).forEach(pkmn -> {
            // type effectiveness 'from' vs opponent and oppend vs 'from'
            var effFromOpp = from.hasPokemon() ? Math.min(1.0, TypeChart.getEffectiveness(from.getBattlePokemon(), pkmn.getBattlePokemon()) / MAX_TYPE_EFFECTIVENESS) : 0.0;
            var effOppFrom = from.hasPokemon() ? Math.min(1.0, TypeChart.getEffectiveness(pkmn.getBattlePokemon(), from.getBattlePokemon()) / MAX_TYPE_EFFECTIVENESS) : 0.0;

            // type effectiveness 'to' vs opponent and opponent vs 'to'
            var effToOpp = Math.min(1.0, TypeChart.getEffectiveness(to, pkmn.getBattlePokemon()) / MAX_TYPE_EFFECTIVENESS);
            var effOppTo = Math.min(1.0, TypeChart.getEffectiveness(pkmn.getBattlePokemon(), to) / MAX_TYPE_EFFECTIVENESS);

            // add effectiveness deltas
            var effFrom = (effFromOpp + (1.0 - effOppFrom)) / 2;
            var effTo = (effToOpp + (1.0 - effOppTo)) / 2;
            ted.add(Math.max(0.0, effTo - effFrom));

            // opponent stats
            var oppEP = from.hasPokemon() ? BattleStates.getTransformationOrEffected(pkmn.getBattlePokemon()) : null;
            double atkOpp = oppEP != null ? oppEP.getAttack() : 0;
            double spaOpp = oppEP != null ? oppEP.getSpecialAttack() : 0;
            double defOpp = oppEP != null ? oppEP.getAttack() : 0;
            double spdOpp = oppEP != null ? oppEP.getSpecialAttack() : 0;

            // stats of 'from' relative to opponent
            var atkFromN = Math.min(1.0, atkFrom / defOpp);
            var spaFromN = Math.min(1.0, spaFrom / spdOpp);
            var defFromN = Math.min(1.0, defFrom / atkOpp);
            var spdFromN = Math.min(1.0, spdFrom / spaOpp);

            // stats of 'to' relative to opponent
            var atkToN = Math.min(1.0, atkTo / defOpp);
            var spaToN = Math.min(1.0, spaTo / spdOpp);
            var defToN = Math.min(1.0, defTo / atkOpp);
            var spdToN = Math.min(1.0, spdTo / spaOpp);
            
            // add stats delta
            var statsFrom = (atkFromN + spaFromN + defFromN + spdFromN) / 4;
            var statsTo = (atkToN + spaToN + defToN + spdToN) / 4;
            std.add(Math.max(0.0, statsTo - statsFrom), STATS_WEIGHT);

            // add opponent health delta
            var hld = gaussNorm(pkmn.getBattlePokemon().getHealth()/(2.0 * pkmn.getBattlePokemon().getMaxHealth()), rngRange(0, this.maxSelectMargin));
            std.add(hld, HEALTH_WEIGHT);

            // add level difference delta ('to' relative to opponent)
            ldd.add(oppEP != null ? Math.min(1.0, toEP.getLevel() / (oppEP.getLevel() * LEVEL_DIFF_FACTOR)) : gaussNorm(0.5, 0.5));

            ModCommon.LOG.info(String.format("\n=== SWITCH STATS [%s -> %s]:"
                + "\n  effFromOpp: %.2f, effOppFrom: %.2f, effToOpp: %.2f, effOppTo: %.2f, effFrom: %.2f, effTo: %.2f"
                + "\n  atkFromN: %.2f, spaFromN: %.2f, defFromN: %.2f, spdFromN: %.2f, statsFrom: %.2f"
                + "\n  atkToN: %.2f, spaToN: %.2f, defToN: %.2f, spdToN: %.2f, statsTo: %.2f, hld: %.2f",
                from.hasPokemon() ? from.getBattlePokemon().getName().getString() : "<dead>", to.getName().getString(),
                effFromOpp, effOppFrom, effToOpp, effOppTo, effFrom, effTo,
                atkFromN, spaFromN, defFromN, spdFromN, statsFrom,
                atkToN, spaToN, defToN, spdToN, statsTo, hld));
        });

        // relative health of 'from'
        var fhCur = (double)(from.hasPokemon() ? from.getBattlePokemon().getHealth() : 0);
        var fhMax = (double)(from.hasPokemon() ? from.getBattlePokemon().getMaxHealth() : 1);
        var fhRel = fhCur/fhMax;

        // relative health of 'to'
        var thRel = to.getHealth()/(double)to.getMaxHealth();

        // add relative health delta
        std.add(Math.max(0.0, thRel - fhRel), HEALTH_WEIGHT);
        
        // adjusts rating on first turn of pokemon (except on battle start)
        var agef = (!from.hasPokemon() || from.getBattle().getTurn() == 0 || BattleStates.get(from.getBattle()).getPokemonState(from.getBattlePokemon()).age(Custom.TURN) > 1) ? 1.0 : (1.0 - rngSin());

        // stats and status delta
        var sts = std.getWeightedSum() / std.getTotalWeight();

        // type effectiveness delta
        var tpe = ted.getWeightedSum() / ted.getTotalWeight();

        // level diff delta
        var ldf = gaussNorm(ldd.getWeightedSum() / ldd.getTotalWeight(), rngRange(0, this.maxSelectMargin));

        // dynamax factor
        var dmf = (from.hasPokemon() && BattleStates.get(from.getBattle()).getPokemonState(from.getBattlePokemon()).has(BattleEffects.Custom.DYNAMAX)) ? rngRange(Math.pow(DMAX_FACTOR, 2), DMAX_FACTOR) : 1.0;

        // final rating
        var fnd = new WeightedCollection<>();
        fnd.add(sts, DELTA_STATUS_WEIGHT);
        fnd.add(tpe, DELTA_TYPE_EFFECTIVENESS_WEIGHT);
        fnd.add(ldf, DELTA_LEVEL_DIFF_WEIGHT);

        var delta = fnd.getWeightedSum() / fnd.getTotalWeight();
        var deltaBiased = gaussNorm(delta, this.maxSelectMargin * rngRange(0, this.switchBias, true)); // TODO: refactor bias values in other locations (similar to this)
        var rating = deltaBiased * agef * dmf;
        rating = rngRange(Math.pow(rating, RATING_EXP), rating);

        ModCommon.LOG.info(String.format("\n=== SWITCH RATING ==="
            + "\n  fhRel: %.2f, thRel: %.2f"
            + "\n  sts: %.2f, tpe: %.2f, ldf: %.2f, dmf: %.2f, age: %.2f"
            + "\n  delta: %.2f, delta_biased: %.2f, RATING: %.2f",
            fhRel, thRel,
            sts, tpe, ldf, dmf, agef,
            delta, deltaBiased, rating));
            
        return rating;
    }

    private double rngSin() {
        return org.joml.Math.sin(this.rng.nextDouble() * (org.joml.Math.PI/2));
    }

    // min: [0, max]
    // max: [min, 1]
    private double rngRange(double min, double max) {
        return rngRange(min, max, false);
    }

    // min: [0, max]
    // max: [min, 1]
    private double rngRange(double min, double max, boolean optimistic) {
        var range = max - min;
        return min + (optimistic ? rngSin() * range : (1.0 - rngSin()) * range);
    }

    // Normalized distribution. Sig3 is defined as three times the
    // standard deriviation and can be interpreted as total range
    // at which values are to be expected.
    // mean: [0, 1]
    // sig3: [0, 1]
    private double gaussNorm(double mean, double sig3) {
        return Math.clamp(this.rng.nextGaussian(mean, sig3 / 3.0), 0.0, 1.0);
    }
}
