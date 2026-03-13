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
package com.gitlab.srcmc.rctapi.api.events;

import java.util.Map;

import com.gitlab.srcmc.rctapi.api.battle.BattleManager;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;
import com.gitlab.srcmc.rctapi.api.trainer.Trainer;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerRegistry;

/**
 * Provides access to all {@link EventType}s defined by this api.
 */
public final class Events {
    /**
     * Fired whenever a {@link Trainer} is registred to a {@link TrainerRegistry}.
     */
    public static final EventType<Map.Entry<String,Trainer>> TRAINER_REGISTRED = new EventType<>();

    /**
     * Fired whenever a {@link Trainer} is unregistered from a {@link TrainerRegistry}.
     */
    public static final EventType<Map.Entry<String,Trainer>> TRAINER_UNREGISTRED = new EventType<>();

    /**
     * Fired whenever a battle was successfully started with a {@link BattleManager}.
     */
    public static final EventType<BattleState> BATTLE_STARTED = new EventType<>();

    /**
     * Fired whenever a battle, that previously has been started with a {@link
     * BattleManager}, has ended.
     */
    public static final EventType<BattleState> BATTLE_ENDED = new EventType<>();

    // no instances of this class
    private Events() {}
}
