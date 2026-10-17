/*
 * This file is part of Radical Cobblemon Trainers API.
 * Copyright (c) 2026, HDainester, All rights reserved.
 * 
 * Radical Cobblemon Trainers API can be redistributed and/or modified under the terms of the
 * Mod Community License (MCOML).
 * 
 * In short, you may share or modify the source code as you wish, as long as the
 * work stays under this license, and if you have modified the code, you must:
 * 
 *   (a) state your changes if you don't use an SVC like Git
 *   (b) list the original authors (as listed in the copyright at the top of
 *       this license)
 * 
 * When sharing binaries, you must adhere to a few more rules. Either:
 * 
 *   (a) your derivative work differs sufficiently from the original or
 *   (b) you have received written permission from all Project Owners
 * 
 * Radical Cobblemon Trainers API is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the MCOML for more details.
 * 
 * You should have received a copy of the MCOML along with Radical Cobblemon Trainers API.
 * If not, see <https://gitlab.com/srcmc/mcoml/-/blob/main/v1/license.txt>.
 */
package com.gitlab.srcmc.rctapi.api.ai;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.battles.*;
import com.cobblemon.mod.common.battles.ShowdownMoveset.Gimmick;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.item.battle.BagItem;
import com.cobblemon.mod.common.item.interactive.PotionType;
import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.ai.config.RCTBattleAIConfig;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleEffects;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleScript;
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
    private BattleScript battleScript;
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
        this.battleScript = config.battleScript();
    }

    @Override
    public ShowdownActionResponse choose(ActiveBattlePokemon pkmn, PokemonBattle battle, BattleSide aiSide, ShowdownMoveset moveset, boolean forceSwitch) {
        Debug.log(Debug.AI_CHOICES, () -> ModCommon.LOG.info(String.format(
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

        Debug.log(Debug.POKE_INFO, () -> {
            if(pkmn.hasPokemon()) {
                var ep = pkmn.getBattlePokemon().getEffectedPokemon();
                ModCommon.LOG.info(String.format("[POKE INFO, %s]:"
                    + "\n- species: %s"
                    + "\n- nickname: %s"
                    + "\n- gender: %s"
                    + "\n- ability: %s"
                    + "\n- nature: %s"
                    + "\n- moves: [%s]"
                    + "\n- EVs: [%s]"
                    + "\n- IVs: [%s]"
                    + "\n- heldItem: %s"
                    + "\n- aspects: [%s]"
                    + "\n- tera: %s"
                    + "\n- dynamax: %d"
                    + "\n- gmax: %b"
                    + "\n- shiny: %b",
                    pkmn.getActor().getName().getString(),
                    ep.getSpecies().resourceIdentifier.toString(),
                    String.valueOf(ep.getNickname()),
                    ep.getGender().name(),
                    ep.getAbility().getName(),
                    ep.getNature().getName().toString(),
                    ep.getMoveSet().getMoves().stream().map(m -> m.getName()).reduce((a, b) -> a + ", " + b).orElse(""),
                    Stats.getEntries().stream().map(s -> String.format("%s=%d", s.name(), ep.getEvs().get(s))).reduce((a, b) -> a + ", " + b).orElse(""),
                    Stats.getEntries().stream().map(s -> String.format("%s=%d", s.name(), ep.getIvs().get(s))).reduce((a, b) -> a + ", " + b).orElse(""),
                    String.valueOf(ep.heldItem()),
                    ep.getAspects().stream().reduce((a, b) -> a + ", " + b).orElse(""),
                    ep.getTeraType().getName(),
                    ep.getDmaxLevel(),
                    ep.getGmaxFactor(),
                    ep.getShiny()
                ));
            }
        });

        Debug.log(Debug.BATTLE_CONTEXTS, () -> {
            if(pkmn.isAlive()) {
                BattleEffects.dump(pkmn.getBattlePokemon());
                pkmn.getActor().getSide().getOppositeSide().getActivePokemon()
                    .stream().filter(p -> p.isAlive())
                    .map(p -> p.getBattlePokemon())
                    .forEach(BattleEffects::dump);
            }
        });

        var battleState = BattleStates.get(pkmn.getBattle());
        var actorState = battleState.getActorState(pkmn.getActor());

        if(canAct(pkmn, moveset)) {
            if(canUseGimmick(pkmn, moveset)) {
                if(RCTApi.getInstances()
                    .map(rct -> rct.getValue().getTrainerRegistry().getByOT(pkmn.getBattlePokemon().getEffectedPokemon()))
                    .filter(t -> t != null && t instanceof TrainerNPC).findFirst().orElse(null) instanceof TrainerNPC trainer)
                {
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

                    // check for other choices with the same gimmick and disable current choice if other already attempts to use it
                    if(moveset.getCanDynamax() || moveset.getCanTerastallize() != null || moveset.getCanMegaEvo() || moveset.getCanZMove() != null || moveset.getCanUltraBurst()) {
                        for(var other : actorState.getSelectedMoveSets(battle)) {
                            if(moveset.getCanTerastallize() != null) {
                                if(other.getCanTerastallize() != null) {
                                    moveset.setCanTerastallize(null);
                                }
                            }

                            if(moveset.getCanDynamax()) {
                                if(other.getCanDynamax()) {
                                    moveset.setCanDynamax(false);
                                }
                            }

                            if(moveset.getCanMegaEvo()) {
                                if(other.getCanMegaEvo()) {
                                    moveset.setCanMegaEvo(false);
                                }
                            }

                            if(moveset.getCanZMove() != null || moveset.getCanUltraBurst()) {
                                if(other.getCanZMove() != null || other.getCanUltraBurst()) {
                                    moveset.setCanZMove(null);
                                    moveset.setCanUltraBurst(false);
                                }
                            }
                        }
                    }
                    
                    if(!moveset.getCanDynamax()) {
                        moveset.setMaxMoves(null); // TODO: could this cause issues if transformation would be possible later?
                    }
                }
            }

            var builder = ResponseBuilder
                .create(pkmn, moveset, forceSwitch)
                .battleScript(actorState.getBattleScript(this.battleScript))
                .margin(this.rng.nextDouble(this.maxSelectMargin))
                .random(this.rng);

            if(canUseMove(pkmn, moveset)) {
                // stored until next turn (only matters in battle formats with more than one pokemon on the field per actor)
                actorState.addSelectedMoveSet(battle, moveset);

                builder.suggestMoves(candidates -> candidates
                    .filter(pair -> !(pair.second instanceof ActiveBattlePokemon targetPkmn) || targetPkmn.isAlive())
                    .map(pair -> {
                        if(pair.second instanceof ActiveBattlePokemon targetPkmn) {
                            return new Choice<>(String.format("MOVE %s -> %s", pair.first.id, targetPkmn.getBattlePokemon().getName().getString()), pair, 1.0 - evalMove(pkmn.getBattlePokemon(), targetPkmn.getBattlePokemon(), pair.first));
                        }

                        // non or multi-target move
                        return new Choice<>(String.format("MOVE %s -> <multi/none>", pair.first.id), pair, 1.0 - evalMove(pkmn.getBattlePokemon(), null, pair.first));
                    }));
            }

            if(canUseItem(pkmn, moveset)) {
                builder.suggestItems(candidates -> candidates
                    .map(pair -> new Choice<>(String.format("ITEM %s -> %s", pair.first.getItemName(), pair.second.getName().getString()), pair, 1.0 - evalItem(pair.first, pair.second))));
            }

            if(forceSwitch || canSwitch(pkmn, moveset)) {
                if(forceSwitch || !pkmn.hasPokemon() || !BattleEffects.Pokemon.State.trapped(pkmn.getBattlePokemon())) {
                    builder.suggestSwitches(candidates -> candidates
                        .map(bp -> new Choice<>(String.format("SWITCH %s -> %s", pkmn.isAlive() ? pkmn.getBattlePokemon().getName().getString() : "<dead>", bp.getName().getString()), bp, 1.0 - evalSwitch(pkmn, bp))));
                }
            }

            return builder.response();
        }

        return ResponseBuilder.pass(pkmn).response();
    }

    private static boolean canAct(ActiveBattlePokemon pkmn, ShowdownMoveset moveset) {
        return !pkmn.hasPokemon() || !pkmn.getBattlePokemon().getEffectedPokemon().getAbility().getName().equals("commander") || pkmn.getSidePokemon().stream().filter(p -> p != pkmn && p.hasPokemon()).noneMatch(p -> p.getBattlePokemon().getEffectedPokemon().getSpecies().showdownId().equals("dondozo"));
    }

    private static boolean canUseGimmick(ActiveBattlePokemon pkmn, ShowdownMoveset moveset) {
        return canUseMove(pkmn, moveset);
    }

    private static boolean canUseMove(ActiveBattlePokemon pkmn, ShowdownMoveset moveset) {
        return moveset != null && pkmn.hasPokemon();
    }

    private static boolean canUseItem(ActiveBattlePokemon pkmn, ShowdownMoveset moveset) {
        return pkmn.hasPokemon();
    }

    private static boolean canSwitch(ActiveBattlePokemon pkmn, ShowdownMoveset moveset) {
        return true;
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
                h = from.getHealth()/(double)from.getMaxHealth();
                e *= h * h;
                break;
            case MALUS:
                e = !ally ? (1.0 - rngSin()) * Math.min(1.0, Math.max(0.0, rngSin() + BattleEffects.Pokemon.Boost.avg(to) * 5)) * this.statusMoveBias : 0;
                h = to.getHealth()/(double)to.getMaxHealth();
                e *= h * h;
                break;
            case STATUS:
                e = !ally ? ((!BattleEffects.Pokemon.Status.any(to) && !BattleEffects.Pokemon.Volatile.any(to)) ? (1.0 - rngSin()) : rngSin()*this.maxSelectMargin)*this.statusMoveBias : 0;

                // lower rating if status moves are used subsequently
                var used = BattleStates.get(from.getActor().getBattle()).getPokemonState(from).age(Custom.USED_STATUS);
                var targets = ally ? from.getActor().getActivePokemon().size() : to.getActor().getActivePokemon().size();
                var r = (1.0 - Math.min(1.0, used / (double)targets) * rngSin());
                e *= r;
                break;
            case DAMAGE:
                var dmg = damageFraction(to.getHealth(), PokeMath.damage(from, to, move));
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

    static double damageFraction(int targetHealth, double damage) {
        return targetHealth > 0 ? Math.min(targetHealth, damage) / targetHealth : 0.0;
    }

    private double evalItem(BagItem item, BattlePokemon to) {
        if(item instanceof PotionType potion) {
            var amount = potion == PotionType.POTION ? Math.min(20, to.getMaxHealth())
                : potion == PotionType.SUPER_POTION ? Math.min(50, to.getMaxHealth())
                : potion == PotionType.HYPER_POTION ? Math.min(200, to.getMaxHealth())
                : potion == PotionType.MAX_POTION ? to.getMaxHealth()
                : potion == PotionType.FULL_RESTORE ? to.getMaxHealth() : 0;

            // chance increases the longer the pokemon is on the field (max chance after 3 turns)
            var turnFactor = to.isSentOut() ? gaussNorm(Math.min(1.0, BattleStates.get(to.getActor().battle).getPokemonState(to).age(BattleEffects.Custom.TURN) / 3.0)) : 1.0;
            var estHeal = (Math.min(to.getMaxHealth(), to.getHealth() + amount) - to.getHealth())/(double)amount;
            return turnFactor * Math.min(1.0, (amount/(double)to.getMaxHealth()) * (1.0 - to.getHealth()/(double)to.getMaxHealth())*Math.min(1.0, estHeal * (to.isSentOut() ? 1 : 0.75) * (BattleEffects.Pokemon.Status.any(to) && potion.getCuresStatus() ? 1.25 : 1)) * this.itemBias);
        }

        return 0;
    }

    private static final int STATUS_WEIGHT = 8;
    private static final int BOOSTS_WEIGHT = 6;
    private static final int TYPING_WEIGHT = 48;
    private static final int HEALTH_WEIGHT = 6;

    private static final double STATUS_FACTOR = 0.5;
    private static final double BOOSTS_FACTOR = 0.5;
    private static final double DMAX_FACTOR = 0.25;
    
    private static final double MAX_TYPE_EFFECTIVENESS = 2.0;
    private static final double DEFAULT_SIG3 = 0.125;
    private static final double RATING_EXP = 1.25;

    private double evalSwitch(ActiveBattlePokemon from, BattlePokemon to) {
        // normalized values
        var deltas = new WeightedCollection<Double>();
        
        // stat boosts
        var bsd = gaussNorm(from.hasPokemon() ? Math.max(0.0, Math.min(1.0, BOOSTS_FACTOR - BattleEffects.Pokemon.Boost.avg(from.getBattlePokemon()))) : 0.0, DEFAULT_SIG3);
        deltas.add(bsd, BOOSTS_WEIGHT);

        // status effects 'from'
        var sad = gaussNorm(from.hasPokemon() && (BattleEffects.Pokemon.Status.any(from.getBattlePokemon()) || BattleEffects.Pokemon.Volatile.any(from.getBattlePokemon())) ? STATUS_FACTOR : 0.0, DEFAULT_SIG3);
        deltas.add(sad, STATUS_WEIGHT);
        
        // status effects 'to' (not sure how to evaluate)
        // deltas.add(BattleEffects.Pokemon.Status.any(to) ? gaussNorm(0.5, DEFAULT_SIG3) : 0.0);
        
        // (s)atk/(s)def and type effectiveness
        // var fromEP = from.hasPokemon() ? BattleStates.getTransformationOrEffected(from.getBattlePokemon()) : null;
        var toEP = BattleStates.getTransformationOrEffected(to);

        var oppStatsAll = new int[]{0};
        var oppCount = new int[]{0};

        to.getActor().getSide().getOppositeSide().getActivePokemon().stream().filter(ActiveBattlePokemon::hasPokemon).forEach(pkmn -> {
            // type effectiveness 'from' vs opponent and opponent vs 'from'
            var effFromOpp = from.hasPokemon() ? Math.min(1.0, TypeChart.getAverageEffectiveness(from.getBattlePokemon(), pkmn.getBattlePokemon()) / MAX_TYPE_EFFECTIVENESS) : 0.0;
            var effOppFrom = from.hasPokemon() ? Math.min(1.0, TypeChart.getAverageEffectiveness(pkmn.getBattlePokemon(), from.getBattlePokemon()) / MAX_TYPE_EFFECTIVENESS) : 0.0;

            // type effectiveness 'to' vs opponent and opponent vs 'to'
            var effToOpp = Math.min(1.0, TypeChart.getAverageEffectiveness(to, pkmn.getBattlePokemon()) / MAX_TYPE_EFFECTIVENESS);
            var effOppTo = Math.min(1.0, TypeChart.getAverageEffectiveness(pkmn.getBattlePokemon(), to) / MAX_TYPE_EFFECTIVENESS);

            // add effectiveness deltas
            var effFrom = from.hasPokemon() ? (effFromOpp + (1.0 - effOppFrom)) / 2 : 0.0;
            var effTo = (effToOpp + (1.0 - effOppTo)) / 2;
            var efd = gaussClamp(sinPI_2(effTo - effFrom), DEFAULT_SIG3, -1.0, 1.0);
            deltas.add(efd, TYPING_WEIGHT);

            // opponent stats
            if(pkmn.hasPokemon()) {
                var oppEP = BattleStates.getTransformationOrEffected(pkmn.getBattlePokemon());
                oppStatsAll[0] += oppEP.getAttack() + oppEP.getDefence() + oppEP.getSpecialAttack() + oppEP.getSpecialDefence() + oppEP.getSpeed();
                oppCount[0]++;
            }
        });

        // stats average
        var toStatsAll = toEP.getAttack() + toEP.getDefence() + toEP.getSpecialAttack() + toEP.getSpecialDefence() + toEP.getSpeed();
        var toStatsAvg = toStatsAll / 5.0;
        var oppStatsAvg = oppCount[0] > 0 ? oppStatsAll[0] / (oppCount[0] * 5.0) : 0;
        var statsFactor = oppStatsAvg > 0 ? toStatsAvg / oppStatsAvg : 1.0;

        // relative health of 'from'
        var fhCur = (double)(from.hasPokemon() ? from.getBattlePokemon().getHealth() : 0);
        var fhMax = (double)(from.hasPokemon() ? from.getBattlePokemon().getMaxHealth() : 1);
        var fhRel = fhCur/fhMax;

        // relative health of 'to'
        var thRel = to.getHealth()/(double)to.getMaxHealth();

        // add relative health delta
        deltas.add(gaussClamp(thRel - fhRel, DEFAULT_SIG3, -1.0, 1.0), HEALTH_WEIGHT);
        
        // adjusts rating on first turn of pokemon (except on battle start)
        var agef = (!from.hasPokemon() || from.getBattle().getTurn() == 0 || BattleStates.get(from.getBattle()).getPokemonState(from.getBattlePokemon()).age(Custom.TURN) > 1) ? 1.0 : gaussNorm();

        // dynamax factor
        var dmf = (from.hasPokemon() && BattleStates.get(from.getBattle()).getPokemonState(from.getBattlePokemon()).has(BattleEffects.Custom.DYNAMAX)) ? rngRange(Math.pow(DMAX_FACTOR, 2), DMAX_FACTOR) : 1.0;

        // final rating (biased)
        var delta = Math.max(0, deltas.getWeightedSum()) / deltas.getTotalWeight();
        var deltaBiased = gaussClamp(delta, this.switchBias / 2.0, delta, 1.0); // TODO: refactor bias values in other locations (similar to this)
        var rating = Math.min(1.0, deltaBiased * agef * dmf * statsFactor);
        rating = rngRange(Math.pow(rating, RATING_EXP), rating);
        return rating;
    }

    private double sinPI_2(double value) {
        return org.joml.Math.sin(value * (org.joml.Math.PI/2));
    }

    private double rngSin() {
        return sinPI_2(this.rng.nextDouble() * (org.joml.Math.PI/2));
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

    // Clamped normal distribution [0, 1] with mean = 0.5 and sig3 = 1.0.
    private double gaussNorm() {
        return gaussNorm(0.5);
    }

    // Clamped normal distribution [0, 1] with sig3 = 1.0.
    // mean: [0, 1]
    private double gaussNorm(double mean) {
        return gaussNorm(mean, 1.0);
    }

    // Clamped normal distribution [0, 1]. Sig3 is defined as three times
    // the standard deriviation and can be interpreted as total range
    // at which values are to be expected.
    // mean: [0, 1]
    // sig3: [0, 1]
    private double gaussNorm(double mean, double sig3) {
        return gaussClamp(mean, sig3, 0.0, 1.0);
    }

    // Clamped normal distribution [min, max]. Sig3 is defined as three times
    // the standard deriviation and can be interpreted as total range
    // at which values are to be expected.
    private double gaussClamp(double mean, double sig3, double min, double max) {
        return Math.clamp(this.rng.nextGaussian(mean, sig3 / 3.0), min, max);
    }
}
