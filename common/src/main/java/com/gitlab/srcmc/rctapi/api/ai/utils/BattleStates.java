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
package com.gitlab.srcmc.rctapi.api.ai.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.pokemon.PokemonPropertyExtractor;
import com.cobblemon.mod.common.battles.ShowdownMoveset;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.pokemon.Pokemon;

/**
 * Utility class to keep track of information throughout a battle.
 */
public final class BattleStates {
    public static class ActorState {
        private final Set<BattlePokemon> switchChoices = new HashSet<>();
        private final Set<String> gimmicks = new HashSet<>();
        private final Map<Integer, List<ShowdownMoveset>> movesets = new HashMap<>();

        public void addGimmick(String showdownId) {
            this.gimmicks.add(showdownId);
        }

        public boolean hasGimmick(String showdownId) {
            return this.gimmicks.contains(showdownId);
        }

        public void addSelectedMoveSet(PokemonBattle battle, ShowdownMoveset moveset) {
            this.movesets.compute(battle.getTurn(), (k, v) -> {
                if(v == null) {
                    v = new ArrayList<>();
                }

                v.add(moveset);
                return v;
            });
        }

        public List<ShowdownMoveset> getSelectedMoveSets(PokemonBattle battle) {
            return Collections.unmodifiableList(this.movesets.getOrDefault(battle.getTurn(), List.of()));
        }

        public void setWillBeSwitchedIn(BattlePokemon pkmn) {
            this.setWillBeSwitchedIn(pkmn, true);
        }

        public void setWillBeSwitchedIn(BattlePokemon pkmn, boolean value) {
            if(value) {
                this.switchChoices.add(pkmn);
            } else {
                this.switchChoices.remove(pkmn);
            }
        }

        public boolean willBeSwitchedIn(BattlePokemon pkmn) {
            return this.switchChoices.contains(pkmn);
        }
        
        public void nextRequest() {
            this.switchChoices.clear();
        }
    }

    public static class PokemonState {
        private static final int[] ZERO = new int[]{0};
        private Map<BattleEffects.Custom, int[]> turnEffectCounters = new HashMap<>();
        private Pokemon transformation;
        private long effects;

        private PokemonState() {
        }

        public void nextTurn() {
            if(!this.has(BattleEffects.Custom.TURN)) {
                this.add(BattleEffects.Custom.TURN);
            }
            
            var it = this.turnEffectCounters.entrySet().iterator();

            while(it.hasNext()) {
                var e = it.next();

                if(e.getValue()[0]-- <= 0) {
                    this.effects ^= e.getKey().mask();
                    it.remove();
                }
            }
        }

        public void setTransformation(BattlePokemon target) {
            this.transformation = target.getEffectedPokemon().createPokemonProperties(PokemonPropertyExtractor.ALL).create();
        }

        public Pokemon getTransformation() {
            return this.transformation;
        }

        public boolean has(BattleEffects.Custom e) {
            return (e.mask() & this.effects) != 0;
        }

        public int age(BattleEffects.Custom e) {
            return this.has(e) ? e.expires() - this.turnEffectCounters.getOrDefault(e, ZERO)[0] : 0;
        }

        public void add(BattleEffects.Custom e) {
            if(e.expires() >= 0) {
                this.turnEffectCounters.put(e, new int[]{e.expires()});
            }

            this.effects |= e.mask();
        }

        public boolean expire(BattleEffects.Custom e) {
            if(this.has(e)) {
                this.turnEffectCounters.put(e, new int[]{0});
                return true;
            }

            return false;
        }

        public void onSwitch(BattlePokemon target) {
            var targetState = BattleStates.get(target.actor.battle).getPokemonState(target);

            for(var e : BattleEffects.Custom.values()) {
                if(e.isVolatile()) {                    
                    if((targetState.effects & e.mask()) != 0) {
                        targetState.effects ^= e.mask();
                        targetState.turnEffectCounters.remove(e);
                    }
                }

                if(e.canBePassed() && (this.effects & e.mask()) != 0) {
                    targetState.effects |= e.mask();

                    if(e.expires() >= 0) {
                        targetState.turnEffectCounters.put(e, this.turnEffectCounters.get(e));
                    }
                }

                if(e.isVolatile()) {
                    if((this.effects & e.mask()) != 0) {
                        this.effects ^= e.mask();
                        this.turnEffectCounters.remove(e);
                    }
                }
            }

            this.transformation = null;
            targetState.transformation = null;
        }
    }

    public static class BattleState {
        private Map<BattlePokemon, PokemonState> pokemonStates = new HashMap<>();
        private Map<BattleActor, ActorState> actorStates = new HashMap<>();
        private BattleScript battleScript;

        private BattleState() {
        }

        public BattleScript getBattleScript(BattleScript origin) {
            return this.battleScript != null ? this.battleScript : (this.battleScript = origin.start());
        }

        public PokemonState getPokemonState(BattlePokemon pkmn) {
            return this.pokemonStates.computeIfAbsent(pkmn, k -> new PokemonState());
        }

        public ActorState getActorState(BattleActor actor) {
            return this.actorStates.computeIfAbsent(actor, k -> new ActorState());
        }
    }

    public static BattleState get(PokemonBattle battle) {
        if(!battle.getEnded()) {
            return BattleStates.STATES.computeIfAbsent(battle.getBattleId(), k -> new BattleState());
        }

        return new BattleState();
    }

    public static Pokemon getTransformationOrEffected(BattlePokemon pkmn) {
        var transformation = BattleStates.get(pkmn.actor.battle).getPokemonState(pkmn).getTransformation();
        return transformation != null ? transformation : pkmn.getEffectedPokemon();
    }

    public static void notifyBattleEnded(PokemonBattle battle) {
        BattleStates.STATES.remove(battle.getBattleId());
    }

    private static Map<UUID, BattleState> STATES = new HashMap<>();
    private BattleStates() {}
}
