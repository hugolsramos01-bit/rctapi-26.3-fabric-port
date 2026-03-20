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
package com.gitlab.srcmc.rctapi.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;

import net.minecraft.world.entity.LivingEntity;

/**
 * Serves as hook between Cobblemons pokemon/trainer relation and trainers
 * registered by this api.
 */
@Mixin(value = Pokemon.class, priority = 7777)
public abstract class PokemonMixin {
    // initialized in all constructors
    private Pokemon self;

    /**
     * Keep a reference of this from type Pokemon to avoid repeated casting.
     */
    @Inject(method = "<init>*", at = @At("TAIL"), remap = false)
    private void inject$init(CallbackInfo ci) {
        this.self = (Pokemon)(Object)this;
    }

    /**
     * Look up entity from trainers registered to this api.
     */
    @Inject(method = "getOwnerEntity", at = @At("RETURN"), remap = false, cancellable = true)
    private void inject$getOwnerEntity(CallbackInfoReturnable<LivingEntity> cir) {
        if(cir.getReturnValue() == null) {
            if(RCTApi.getInstances().map(e -> e.getValue().getTrainerRegistry().getByOT(this.self)).dropWhile(n -> !(n instanceof TrainerNPC)).findFirst().orElse(null) instanceof TrainerNPC npc) {
                var entity = this.self.getEntity();
                cir.setReturnValue(npc.getEntity(entity != null ? entity.getBattle() : null));
            }
        }
    }
}
