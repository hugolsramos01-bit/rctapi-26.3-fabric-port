package com.gitlab.srcmc.rctapi.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.trainer.Trainer;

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
    private void injectGetOwnerEntity(CallbackInfoReturnable<LivingEntity> cir) {
        if(cir.getReturnValue() == null) {
            Trainer npc;

            if((npc = RCTApi.getInstances().map(e -> e.getValue().getTrainerRegistry().getByOT(this.self)).dropWhile(n -> n == null).findFirst().orElse(null)) != null) {
                cir.setReturnValue(npc.getEntity());
            }
        }
    }
}
