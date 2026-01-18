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
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.ShoulderRidingEntity;
import net.minecraft.world.level.Level;

/**
 * Some adjustments regarding pokemon entities sent out by trainers.
 */
@Mixin(value = PokemonEntity.class)
public abstract class PokemonEntityMixin extends ShoulderRidingEntity {
    @Shadow(remap = false)
    public abstract Pokemon getPokemon();

    @Shadow(remap = false)
    public abstract UUID getBattleId();

    @Shadow(remap = false)
    public abstract boolean isBattleClone();

    @Shadow(remap = false)
    public abstract int getTicksLived();

    protected PokemonEntityMixin(EntityType<? extends ShoulderRidingEntity> entityType, Level level) {
        super(entityType, level);
    }
    /**
     * Try recall if owner doesn't exist anymore or is not in a battle.
     */
    @Override
    public void tick() {
        super.tick();
        
        if(this.getTicksLived() > 10 && this.isBattleClone()) {
            var owner = this.getPokemon().getOwnerEntity();

            if(owner == null || !owner.isAlive() || BattleRegistry.getBattle(this.getBattleId()) == null) {
                this.getPokemon().tryRecallWithAnimation();
            }
        }
    }
}
