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
package com.gitlab.srcmc.rctapi.api.trainer;

import org.jetbrains.annotations.NotNull;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.gitlab.srcmc.rctapi.api.util.Text;

import net.minecraft.world.entity.LivingEntity;

/**
 * Defines the required functionality of a trainer.
 */
public interface Trainer {
    /**
     * Retrieves the name of this trainer.
     * 
     * @return Trainer name.
     */
    @NotNull Text getName();

    /**
     * Retrieves the {@link Pokemon} team of this trainer.
     * 
     * @return Array of {@link Pokemon}.
     */
    @NotNull Pokemon[] getTeam();

    /**
     * Retrieves the {@link LivingEntity} associated with this trainer.
     * 
     * @return {@link LivingEntity} associated with this trainer.
     */
    @NotNull LivingEntity getEntity();
}
