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
import java.util.concurrent.ConcurrentLinkedDeque;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.BattleCaptureAction;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.dispatch.BattleDispatch;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;
import com.google.common.collect.Streams;

import kotlin.Pair;

@Mixin(value = PokemonBattle.class, priority = 7777)
public abstract class PokemonBattleMixin {
    @Shadow(remap = false)
    public abstract BattleFormat getFormat();

    @Shadow(remap = false)
    public abstract Iterable<BattleActor> getActors();

    @Shadow(remap = false)
    public abstract List<BattleCaptureAction> getCaptureActions();

    @Shadow(remap = false)
    public abstract Pair<BattleActor, ActiveBattlePokemon> getActorAndActiveSlotFromPNX(String pnx);

    @Invoker(value = "checkForfeit", remap = false)
    public abstract boolean invoke$checkForfeit();

    @Invoker(value = "checkFleeAttempt", remap = false)
    public abstract boolean invoke$checkFleeAttempt();
    
    @Shadow(remap = false)
    public abstract int getTurn();

    @Shadow(remap = false)
    public abstract ConcurrentLinkedDeque<BattleDispatch> getDispatches();

    @Shadow(remap = false)
    public abstract void checkForInputDispatch();

    // initialized in all constructors
    private PokemonBattle self;

    /**
     * Keep a reference of this from type PokemonBattle to avoid repeated casting.
     */
    @Inject(method = "<init>*", at = @At("TAIL"), remap = false)
    private void inject$init(CallbackInfo ci) {
        this.self = (PokemonBattle)(Object)this;
    }

    /**
     * It is possible that actors may not need to make a choice yet also don't
     * have any responses in queue (ShowdownActionRequest#getWait() == true).
     * For example in multi-battles if pokemon faint on both sides except for
     * one player actor (can be tested with 'Earthquake'). Also sligthly adjusted
     * 'readyForInput' condition.
     */
    @Inject(method = "checkForInputDispatch", at = @At("HEAD"), remap = false, cancellable = true)
    private void injectCheckForInputDispatch(CallbackInfo ci) {
        if(BattleState.findFirst(this.self) != null) {
            if(this.invoke$checkForfeit()) {
                ci.cancel();
                return;
            }

            if(this.invoke$checkFleeAttempt()) {
                ci.cancel();
                return;
            }

            var actors = Streams.stream(this.getActors()).filter(a -> a.getPokemonList().stream().anyMatch(p -> p.getHealth() > 0)).toList();
            var readyToInput = actors.stream().allMatch(a -> !a.getMustChoose() && (!a.getResponses().isEmpty() || a.getRequest() == null || a.getRequest().getWait()));

            if(readyToInput && this.getCaptureActions().isEmpty()) {
                actors.stream().forEach(a -> {
                    if(!a.getResponses().isEmpty()) {
                        a.writeShowdownResponse(); // sets request to null
                    } else {
                        a.setRequest(null);
                    }
                });
            }

            ci.cancel();
        }
    }
}
