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
package com.gitlab.srcmc.rctapi.mixins;

import java.util.List;
import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.AIBattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleStates;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;

import kotlin.Unit;

/**
 * Restricts usage of bag items based on configurable limits per battle.
 * 
 * @see BagItemInstructionMixin
 */
@Mixin(value = BattleActor.class, priority = 7777)
public abstract class BattleActorMixin {
    @Shadow(remap = false)
    public abstract PokemonBattle getBattle();

    @Shadow(remap = false)
    public abstract List<ActiveBattlePokemon> getActivePokemon();

    @Shadow(remap = false)
    public abstract UUID getUuid();

    @Shadow(remap = false)
    public abstract void setMustChoose(boolean mustChoose);

    // initialized in all constructors
    private BattleActor self;

    /**
     * Keep a reference of this from type BattleActor to avoid repeated casting.
     */
    @Inject(method = "<init>*", at = @At("TAIL"), remap = false)
    private void inject$init(CallbackInfo ci) {
        this.self = (BattleActor)(Object)this;
    }

    // DEPRECATED since Cobblemon 1.8: Apparently fixed (-> (new) cause of softlock when both sides fainted)
    // Dispatches the update of 'mustChoose = true' for ai battle actors
    // instead of setting it immediately. This avoids possible softlocks
    // in the upkeep phase of multi-battles.
    // @Inject(method = "postUpdate", at = @At("TAIL"), remap = false)
    // private void inject$postUpdate(CallbackInfo ci) {
    //     if(BattleState.findFirst(this.getBattle()) != null) {
    //         if(this.self instanceof AIBattleActor) {
    //             this.setMustChoose(false);
    //             this.getBattle().dispatchGo(() -> {
    //                 this.setMustChoose(true);
    //                 return Unit.INSTANCE;
    //             });
    //         }
    //     }
    // }

    // Updates active pokemon turn state.
    @Inject(method = "turn", at = @At("HEAD"), remap = false)
    private void injectTurn(CallbackInfo ci) {
        if(BattleState.findFirst(this.getBattle()) != null) {
            var bs = BattleStates.get(this.getBattle());
            this.getActivePokemon().stream()
                .filter(ActiveBattlePokemon::hasPokemon)
                .forEach(pkmn  -> bs.getPokemonState(pkmn.getBattlePokemon()).nextTurn());
        }
    }

    // This is the only place I could figure to prevent the usage of items for any
    // battle actors. By the looks of it it shouldn't have any other than the desired
    // effect (especially since this injection only is effective in trainer battles
    // started by this api due to the check for a known battle state).
    @Inject(method = "canFitForcedAction", at = @At("RETURN"), remap = false, cancellable = true)
    private void injectCanFitForcedAction(CallbackInfoReturnable<Boolean> cir) {
        if(cir.getReturnValue()) {
            var battleState = BattleState.findFirst(this.getBattle());

            if(battleState != null) {
                var maxItems = battleState.getRules().getMaxItemUses();
                
                if(maxItems >= 0) {
                    var actorState = battleState.getState(this.getUuid());
                    cir.setReturnValue(actorState.getItemsUsed() < maxItems);
                }
            }
        }
    }
}
