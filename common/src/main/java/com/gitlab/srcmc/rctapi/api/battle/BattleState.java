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
package com.gitlab.srcmc.rctapi.api.battle;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.trainer.Trainer;

/**
 * Contains information about an ongoing trainer battle.
 */
public class BattleState {
    private final Map<UUID, ActorState> actorStates = new HashMap<>();
    private final PokemonBattle battle;
    private final BattleFormatProvider format;
    private final BattleRules rules;
    private final List<Trainer> participants1;
    private final List<Trainer> participants2;
    protected boolean endForced;

    /**
     * Creates a new battle state for the given {@link PokemonBattle}.
     * 
     * @param battle {@link PokemonBattle} referenced by this battle state.
     * @param format {@link BattleFormatProvider} for the battle.
     * @param rules {@link BattleRules} enforced on the battle.
     * @param participants1 Trainer participants from the first side.
     * @param participants2 Trainer participants from the second side.
     */
    public BattleState(
        @NotNull PokemonBattle battle,
        @NotNull BattleFormatProvider format,
        @NotNull BattleRules rules,
        @NotNull List<Trainer> participants1,
        @NotNull List<Trainer> participants2)
    {
        this.battle = battle;
        this.format = format;
        this.rules = rules;
        this.participants1 = Collections.unmodifiableList(participants1);
        this.participants2 = Collections.unmodifiableList(participants2);
    }

    /**
     * For backwards compat.
     * 
     * @deprecated Use {@link BattleState#BattleState(PokemonBattle, BattleFormatProvider, BattleRules, List, List)} instead.
     */
    @Deprecated(since = "0.14.6-beta")
    public BattleState(
        @NotNull PokemonBattle battle,
        @NotNull BattleFormat format,
        @NotNull BattleRules rules,
        @NotNull List<Trainer> participants1,
        @NotNull List<Trainer> participants2)
    {
        this(battle, (BattleFormatProvider)format, rules, participants1, participants2);
    }

    /**
     * Retrieves the {@link BattleFormatProvider} defined for the battle.
     * 
     * @return {@link BattleFormatProvider} of the battle.
     */
    @NotNull
    public BattleFormatProvider getFormat() {
        return this.format;
    }

    /**
     * Retrieves an {@link ActorState} from this battle state.
     * 
     * @param actorUUID UUID of the {@link BattleActor}.
     * @return The {@link ActorState} of the {@link BattleActor}.
     */
    @NotNull
    public ActorState getState(@NotNull UUID actorUUID) {
        return this.actorStates.computeIfAbsent(actorUUID, k -> new ActorState());
    }

    /**
     * Retrieves the {@link PokemonBattle} referenced by this battle state.
     * 
     * @return {@link PokemonBattle} referenced by this battle state.
     */
    @NotNull
    public PokemonBattle getBattle() {
        return this.battle;
    }

    /**
     * Retrieves the {@link BattleRules} enforced on the battle.
     * 
     * @return {@link BattleRules} enforced on the battle.
     */
    @NotNull
    public BattleRules getRules() {
        return this.rules;
    }

    /**
     * Retrieves the {@link Trainer} participants for the first battle side.
     * 
     * @return List of {@link Trainer} participants.
     */
    @NotNull
    public List<Trainer> getParticipants1() {
        return this.participants1;
    }

    /**
     * Retrieves the {@link Trainer} participants for the second battle side.
     * 
     * @return List of {@link Trainer} participants.
     */
    @NotNull
    public List<Trainer> getParticipants2() {
        return this.participants2;
    }

    /**
     * Reports if the {@link Trainer} is participating in the battle associated to this
     * state by checking if it is either contained by participants1 or participants2.
     * 
     * @param trainer {@link Trainer} to check for participation in the battle.
     * @return True if trainer participates in the battle,
     */
    public boolean isParticipating(Trainer trainer) {
        return this.participants1.contains(trainer) || this.participants2.contains(trainer);
    }

    /**
     * Retrieves the winning {@link Trainer} participants of the battle.
     * 
     * @return List of winning {@link Trainer} participants or empty list if the battle has not ended or was a draw.
     */
    @NotNull
    public List<Trainer> getWinners() {
        if(!this.battle.getEnded() || this.battle.getWinners().isEmpty()) {
            return List.of();
        }

        return this.battle.getWinners().getFirst().getSide() == this.battle.getSide1()
            ? this.participants1
            : this.participants2;
    }

    /**
     * Retrieves the losing {@link Trainer} participants of the battle.
     * 
     * @return List of losing {@link Trainer} participants or empty list if the battle has not ended or was a draw.
     */
    @NotNull
    public List<Trainer> getLosers() {
        if(!this.battle.getEnded() || this.battle.getLosers().isEmpty()) {
            return List.of();
        }

        return this.battle.getLosers().getFirst().getSide() == this.battle.getSide1()
            ? this.participants1
            : this.participants2;
    }

    /**
     * Retrieves the battle side of the winning team.
     * 
     * @return Battle side of winning team or 0 if the battle has not ended or was a draw.
     */
    public int getWinnerSide() {
        if(!this.battle.getEnded() || this.battle.getWinners().isEmpty()) {
            return 0;
        }

        return this.battle.getWinners().getFirst().getSide() == this.battle.getSide1() ? 1 : 2;
    }

    /**
     * Retrieves the battle side of the losing team.
     * 
     * @return Battle side of losing team or 0 if the battle has not ended or was a draw.
     */
    public int getLoserSide() {
        if(!this.battle.getEnded() || this.battle.getLosers().isEmpty()) {
            return 0;
        }

        return this.battle.getLosers().getFirst().getSide() == this.battle.getSide1() ? 1 : 2;
    }

    /**
     * Checks if the {@link PokemonBattle} referred to by this state was forcefully ended.
     * 
     * @see {@link BattleManager#end(UUID, boolean)}.
     * @return True if {@link PokemonBattle} was forcefully ended.
     */
    public boolean isEndForced() {
        return this.endForced;
    }

    /**
     * Retrieves the first available {@link BattleState} for the given {@link PokemonBattle}
     * or null if the battle was never registered by this api.
     * 
     * @param battle Active pokemon battle.
     * @return {@link BattleState} for the given {@link PokemonBattle} or null.
     */
    public static @Nullable BattleState findFirst(@NotNull PokemonBattle battle) {
        return BattleState
            .findAll(battle)
            .findFirst().orElse(null);
    }

    /**
     * Retrieves a stream of available {@link BattleState}s for the given
     * {@link PokemonBattle}.
     * 
     * @param battle Active pokemon battle.
     * @return Stream of {@link BattleState}s for the given {@link PokemonBattle}.
     */
    public static Stream<BattleState> findAll(@NotNull PokemonBattle battle) {
        return RCTApi.getInstances()
            .map(e -> e.getValue().getBattleManager()
            .getState(battle.getBattleId()))
            .filter(bs -> bs != null);
    }

    /**
     * Defines the state of a {@link BattleActor} within an active trainer battle.
     */
    public class ActorState {
        private int itemsUsed;

        /**
         * Sets the amount of items used by the {@link BattleActor} during the battle.
         * 
         * @param itemsUsed Number of items used.
         */
        public void setItemsUsed(int itemsUsed) {
            this.itemsUsed = itemsUsed;
        }

        /**
         * Retrieves the amount of items used by the {@link BattleActor} during the battle.
         * 
         * @return Number of items used.
         */
        public int getItemsUsed() {
            return this.itemsUsed;
        }
    }
}
