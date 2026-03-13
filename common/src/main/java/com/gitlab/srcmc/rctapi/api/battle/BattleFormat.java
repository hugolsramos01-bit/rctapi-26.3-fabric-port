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

/**
 * Wrapper enum for supported battle formats provided by Cobblemon.
 */
public enum BattleFormat implements BattleFormatProvider {
    GEN_9_SINGLES(com.cobblemon.mod.common.battles.BattleFormat.Companion.getGEN_9_SINGLES()),
    GEN_9_DOUBLES(com.cobblemon.mod.common.battles.BattleFormat.Companion.getGEN_9_DOUBLES()),
    GEN_9_TRIPLES(com.cobblemon.mod.common.battles.BattleFormat.Companion.getGEN_9_TRIPLES()),
    GEN_9_MULTI(com.cobblemon.mod.common.battles.BattleFormat.Companion.getGEN_9_MULTI());
    // GEN_9_ROYAL(com.cobblemon.mod.common.battles.BattleFormat.Companion.getGEN_9_ROYAL());

    private com.cobblemon.mod.common.battles.BattleFormat cobblemonBattleFormat;

    private BattleFormat(com.cobblemon.mod.common.battles.BattleFormat cobblemonBattleFormat) {
        this.cobblemonBattleFormat = cobblemonBattleFormat;
    }

    /**
     * Retrieves the {@link com.cobblemon.mod.common.battles.BattleFormat} this enum value refers to.
     * 
     * @return Cobblemon {@link com.cobblemon.mod.common.battles.BattleFormat}.
     */
    @Override
    public com.cobblemon.mod.common.battles.BattleFormat getCobblemonBattleFormat() {
        return this.cobblemonBattleFormat;
    }
}
