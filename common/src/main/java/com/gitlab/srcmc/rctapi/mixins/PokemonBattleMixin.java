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

import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.BattleCaptureAction;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.dispatch.BattleDispatch;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;
import com.google.common.collect.Streams;

import kotlin.Pair;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;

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

    @Shadow(remap = false)
    abstract boolean checkForfeit();
    
    @Shadow(remap = false)
    public abstract int getTurn();

    @Shadow(remap = false)
    public abstract ConcurrentLinkedDeque<BattleDispatch> getDispatches();

    @Shadow(remap = false)
    public abstract List<Function0<Unit>> getAfterDispatches();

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
            if(this.checkForfeit()) {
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
