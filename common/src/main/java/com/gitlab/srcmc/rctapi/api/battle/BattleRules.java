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
 *   (a) your derivative work differs by at least 40% from the original or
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

import java.io.Serializable;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerPlayer;

/**
 * Additional rules that are enforced during trainer battles.
 */
public class BattleRules implements Serializable {
    private static final long serialVersionUID = 0L;
    
    protected int maxItemUses = -1;
    protected boolean healPlayers;
    protected boolean adjustPlayerLevels;
    protected boolean adjustNPCLevels;


    public BattleRules() {
    }

    /**
     * @Deprecated This shouldn't have been public in the first place.
     */
    @Deprecated(since = "0.14.6")
    public BattleRules(Builder builder) {
        // for backwards compat (just in case)
        this.maxItemUses = builder.target.maxItemUses;
        this.healPlayers = builder.target.healPlayers;
        this.adjustPlayerLevels = builder.target.adjustPlayerLevels;
        this.adjustNPCLevels = builder.target.adjustNPCLevels;
    }

    /**
     * Retrieves the max amount of items a {@link BattleActor} may use per battle. A
     * negative values implies that there is no limit.
     * 
     * @return Max number of item uses.
     */
    public int getMaxItemUses() {
        return this.maxItemUses;
    }

    /**
     * If enabled the pokemon from {@link TrainerPlayer}s will be healed at the start
     * of a battle.
     * 
     * @return If {@link TrainerPlayer} pokemon are healed at the start of a battle.
     */
    public boolean getHealPlayers() {
        return this.adjustPlayerLevels;
    }

    /**
     * If enabled the levels of pokemon from {@link TrainerPlayer}s will be adjusted
     * according to {@link com.cobblemon.mod.common.battles.BattleFormat#adjustLevel}.
     * 
     * @return If {@link TrainerPlayer}s are affected by {@link com.cobblemon.mod.common.battles.BattleFormat#adjustLevel}.
     */
    public boolean getAdjustPlayerLevels() {
        return this.adjustPlayerLevels;
    }

    /**
     * If enabled the levels of pokemon from {@link TrainerNPC}s will be adjusted
     * according to {@link com.cobblemon.mod.common.battles.BattleFormat#adjustLevel}.
     * 
     * @return If {@link TrainerNPC}s are affected by {@link com.cobblemon.mod.common.battles.BattleFormat#adjustLevel}.
     */
    public boolean getAdjustNPCLevels() {
        return this.adjustNPCLevels;
    }

    /**
     * Builder companion class which allows for optional parameters for parent BattleRules class
     * {@link "<a href="https://java-design-patterns.com/patterns/builder/">Explanation of builder pattern</a>"}
     */
    public static class Builder {
        private BattleRules target = new BattleRules();

        public Builder withMaxItemUses(int maxItemUses) {
            this.target.maxItemUses = maxItemUses;
            return this;
        }

        public Builder withHealPlayers(boolean healPlayers) {
            this.target.healPlayers = healPlayers;
            return this;
        }

        public Builder withAdjustPlayerLevels(boolean adjustPlayerLevels) {
            this.target.adjustPlayerLevels = adjustPlayerLevels;
            return this;
        }

        public Builder withAdjustNPCLevels(boolean adjustNPCLevels) {
            this.target.adjustNPCLevels = adjustNPCLevels;
            return this;
        }

        public BattleRules build() {
            return this.target;
        }
    }
}
