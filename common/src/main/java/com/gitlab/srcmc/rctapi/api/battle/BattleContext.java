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

import java.util.Collections;
import java.util.List;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleSide;

import com.gitlab.srcmc.rctapi.api.trainer.Trainer;

/**
 * Contains information relevant to a {@link PokemonBattle}.
 */
public class BattleContext {
    private List<Trainer> participants1;
    private List<Trainer> participants2;
    private BattleSide battleSide1;
    private BattleSide battleSide2;
    private BattleFormatProvider battleFormat;

    /**
     * Creates a new battle context.
     * 
     * @param participants1 List of {@link Trainer} participants from the first side.
     * @param participants2 List of {@link Trainer} participants from the other side.
     * @param battleSide1 {@link BattleSide} instance of the first side.
     * @param battleSide2 {@link BattleSide} instance of the other side.
     * @param battleFormat {@link BattleFormatProvider} to use.
     */
    public BattleContext(List<Trainer> participants1, List<Trainer> participants2, BattleSide battleSide1, BattleSide battleSide2, BattleFormatProvider battleFormat) {
        this.participants1 = participants1;
        this.participants2 = participants2;
        this.battleSide1 = battleSide1;
        this.battleSide2 = battleSide2;
        this.battleFormat = battleFormat;
    }

    /**
     * For backwards compat.
     * 
     * @deprecated Use {@link BattleContext#BattleContext(List, List, BattleSide, BattleSide, BattleFormatProvider)} instead.
     */
    @Deprecated(since = "0.14.6-beta")
    public BattleContext(List<Trainer> participants1, List<Trainer> participants2, BattleSide battleSide1, BattleSide battleSide2, BattleFormat battleFormat) {
        this(participants1, participants2, battleSide1, battleSide2, (BattleFormatProvider)battleFormat);
    }

    /**
     * Retrieves all {@link Trainer} participants of the first side.
     * 
     * @return List of {@link Trainer} participants.
     */
    public List<Trainer> getParticipants1() {
        return Collections.unmodifiableList(this.participants1);
    }

    /**
     * Retrieves all {@link Trainer} participants of the second side.
     * 
     * @return List of {@link Trainer} participants.
     */
    public List<Trainer> getParticipants2() {
        return Collections.unmodifiableList(this.participants2);
    }

    /**
     * Retrieves the {@link BattleSide} instance of the first side.
     * 
     * @return {@link BattleSide} instance.
     */
    public BattleSide getBattleSide1() {
        return this.battleSide1;
    }

    /**
     * Retrieves the {@link BattleSide} instance of the second side.
     * 
     * @return {@link BattleSide} instance.
     */
    public BattleSide getBattleSide2() {
        return this.battleSide2;
    }

    /**
     * Retrieves the {@link BattleFormatProvider} to use for the battle.
     * 
     * @return {@link BattleFormatProvider} instance.
     */
    public BattleFormatProvider getBattleFormat() {
        return this.battleFormat;
    }
}
