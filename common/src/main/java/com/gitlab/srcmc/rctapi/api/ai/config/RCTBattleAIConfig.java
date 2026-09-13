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
package com.gitlab.srcmc.rctapi.api.ai.config;

import org.jetbrains.annotations.NotNull;

import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.ai.RCTBattleAI;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleScript;
import com.gitlab.srcmc.rctapi.api.util.JTO;

public record RCTBattleAIConfig(
    Double moveBias,
    Double statusMoveBias,
    Double switchBias,
    Double itemBias,
    Double maxSelectMargin,
    BattleScript battleScript)
{
    private static final double DEFAULT_MOVE_BIAS = 1.0;
    private static final double DEFAULT_STATUS_MOVE_BIAS = 0.85;
    private static final double DEFAULT_SWITCH_BIAS = 0.5;
    private static final double DEFAULT_ITEM_BIAS = 0.85;
    private static final double DEFAULT_MAX_SELECT_MARGIN = 0.25;
    private static final BattleScript DEFAULT_BATTLE_SCRIPT = new BattleScript();

    public RCTBattleAIConfig() {
        this(DEFAULT_MOVE_BIAS, DEFAULT_STATUS_MOVE_BIAS, DEFAULT_SWITCH_BIAS, DEFAULT_ITEM_BIAS, DEFAULT_MAX_SELECT_MARGIN, DEFAULT_BATTLE_SCRIPT);
    }

    public RCTBattleAIConfig {
        if(moveBias == null) moveBias = DEFAULT_MOVE_BIAS;
        if(statusMoveBias == null) statusMoveBias =  DEFAULT_STATUS_MOVE_BIAS;
        if(switchBias == null) switchBias =  DEFAULT_SWITCH_BIAS;
        if(itemBias == null) itemBias =  DEFAULT_ITEM_BIAS;
        if(maxSelectMargin == null) maxSelectMargin =  DEFAULT_MAX_SELECT_MARGIN;
        if(battleScript == null) battleScript = DEFAULT_BATTLE_SCRIPT;
    }

    /**
     * Registers the json parser for this config type. Needs to be called as early as
     * possible (e.g. in {@link ModCommon#init()}).
     */
    public static void register() {
        JTO.registerParser("rct", RCTBattleAI::new, RCTBattleAIConfig::new, RCTBattleAIConfig.class);
    }

    public static class Builder {
        private double moveBias = DEFAULT_MOVE_BIAS;
        private double statusMoveBias = DEFAULT_STATUS_MOVE_BIAS;
        private double switchBias = DEFAULT_SWITCH_BIAS;
        private double itemBias = DEFAULT_ITEM_BIAS;
        private double maxSelectMargin = DEFAULT_MAX_SELECT_MARGIN;
        private BattleScript battleScript = DEFAULT_BATTLE_SCRIPT;

        public RCTBattleAIConfig.Builder withMoveBias(double moveBias) {
            this.moveBias = moveBias;

            return this;
        }
        public RCTBattleAIConfig.Builder withStatusMoveBias(double statusMoveBias) {
            this.statusMoveBias = statusMoveBias;

            return this;
        }
        public RCTBattleAIConfig.Builder withSwitchBias(double switchBias) {
            this.switchBias = switchBias;

            return this;
        }
        public RCTBattleAIConfig.Builder withItemBias(double itemBias) {
            this.itemBias = itemBias;

            return this;
        }
        public RCTBattleAIConfig.Builder withMaxSelectMargin(double maxSelectMargin) {
            this.maxSelectMargin = maxSelectMargin;

            return this;
        }
        public RCTBattleAIConfig.Builder withBattleScript(@NotNull BattleScript battleScript) {
            this.battleScript = battleScript;

            return this;
        }

        public RCTBattleAIConfig build() {
            return new RCTBattleAIConfig(
                    this.moveBias,
                    this.statusMoveBias,
                    this.switchBias,
                    this.itemBias,
                    this.maxSelectMargin,
                    this.battleScript
            );
        }
    }
}
