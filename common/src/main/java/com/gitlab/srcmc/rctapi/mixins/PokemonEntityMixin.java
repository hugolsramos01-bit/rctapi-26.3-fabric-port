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
package com.gitlab.srcmc.rctapi.mixins;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.world.entity.LivingEntity;

/**
 * Some adjustments regarding pokemon entities sent out by trainers.
 */
@Mixin(value = PokemonEntity.class)
public abstract class PokemonEntityMixin {
    @Shadow(remap = false)
    public abstract Pokemon getPokemon();

    @Shadow(remap = false)
    public abstract LivingEntity getOwner();

    @Shadow(remap = false)
    public abstract UUID getBattleId();

    @Shadow(remap = false)
    public abstract boolean isBattleClone();

    @Shadow(remap = false)
    public abstract int getTicksLived();

    /**
     * Try recall if owner doesn't exist anymore or is not in a battle.
     */
    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private void inject$tick() {
        if(this.getTicksLived() > 10 && this.isBattleClone()) {
            var owner = this.getOwner();

            if(this.getOwner() == null || !owner.isAlive() || BattleRegistry.getBattle(this.getBattleId()) == null) {
                this.getPokemon().tryRecallWithAnimation();
            }
        }
    }
}
