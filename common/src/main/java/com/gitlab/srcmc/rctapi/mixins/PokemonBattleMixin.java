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
import com.cobblemon.mod.common.api.battles.model.actor.AIBattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.BattleCaptureAction;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.dispatch.BattleDispatch;
import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;
import com.google.common.collect.Streams;

import kotlin.Pair;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;

@Mixin(PokemonBattle.class)
public abstract class PokemonBattleMixin {
    @Shadow(remap = false)
    abstract BattleFormat getFormat();

    @Shadow(remap = false)
    abstract Iterable<BattleActor> getActors();

    @Shadow(remap = false)
    abstract List<BattleCaptureAction> getCaptureActions();

    @Shadow(remap = false)
    abstract Pair<BattleActor, ActiveBattlePokemon> getActorAndActiveSlotFromPNX(String pnx);

    @Shadow(remap = false)
    abstract boolean checkForfeit();
    
    @Shadow(remap = false)
    abstract int getTurn();

    @Shadow(remap = false)
    abstract ConcurrentLinkedDeque<BattleDispatch> getDispatches();

    @Shadow(remap = false)
    abstract List<Function0<Unit>> getAfterDispatches();

    @Shadow(remap = false)
    abstract void checkForInputDispatch();

    // to detect if battle got stuck
    private int _prevDispatches, _prevAfterDispatches;

    /**
     * Battles did in certain circumstances got out-of-sync(?), which appears to be related
     * with the timing of checkForInputDispatches(). To avoid this a check is now only made
     * whenever all dispatched actions have completed (workaround).
     */
    @Inject(method = "tick", at = @At("TAIL"), remap = false)
    private void inject$tick(CallbackInfo ci) {
        if(BattleState.findFirst((PokemonBattle)(Object)this) != null) {
            var hadDispatches = this._prevDispatches != 0 || this._prevAfterDispatches != 0;

            if(this._prevDispatches != this.getDispatches().size()) {
                this._prevDispatches = this.getDispatches().size();
            }

            if(this._prevAfterDispatches != this.getAfterDispatches().size()) {
                this._prevAfterDispatches = this.getAfterDispatches().size();
            }

            if(hadDispatches && this._prevDispatches == 0 && this._prevAfterDispatches == 0) {            
                ModCommon.LOG.info("### EMPTY DISPATCHES ###");

                for(var a : this.getActors()) {
                    ModCommon.LOG.info("MUST CHOOSE: " + a.getName().getString() + ", " + a.getMustChoose() + ", request: " + a.getRequest());
                }

                this.checkForInputDispatch();
            }
        }
    }

    /**
     * It is possible that actors may not need to make a choice yet also don't
     * have any responses in queue (ShowdownActionRequest#getWait() == true).
     * For example in multi-battles if pokemon faint on both sides except for
     * one player actor (can be tested with 'Earthquake'). Also adjusted
     * 'readyForInput' condition (e.g. requires now empty dispatches).
     */
    @Inject(method = "checkForInputDispatch", at = @At("HEAD"), remap = false, cancellable = true)
    private void injectCheckForInputDispatch(CallbackInfo ci) {
        if(BattleState.findFirst((PokemonBattle)(Object)this) != null) {
            if(this.checkForfeit()) {
                ci.cancel();
                return;
            }

            var actors = Streams.stream(this.getActors()).filter(a -> a.getPokemonList().stream().anyMatch(p -> p.getHealth() > 0)).toList();
            var readyToInput = this.getDispatches().size() == 0 && this.getAfterDispatches().size() == 0 && actors.stream().allMatch(a -> (!a.getMustChoose() || a instanceof AIBattleActor) && (!a.getResponses().isEmpty() || a.getRequest() == null || a.getRequest().getWait()));
            ModCommon.LOG.info("CHECK FOR INUT DISPATCH: ready=" + readyToInput);
            actors.stream().forEach(a -> ModCommon.LOG.info("  " + a.getName().getString() + ", " + a.getMustChoose() + ", " + a.getResponses().size() + ", " + a.getRequest() + ", wait: " + (a.getRequest() == null ? "<null>" : a.getRequest().getWait())));

            if(readyToInput && this.getCaptureActions().isEmpty()) {
                actors.stream().forEach(a -> {
                    if(!a.getResponses().isEmpty()) {
                        a.writeShowdownResponse(); // sets request to null
                    } else if(a.getRequest() != null && a.getRequest().getWait()) {
                        a.setRequest(null);
                        a.getResponses().clear();
                    }
                });
            }

            ci.cancel();
        }
    }

    /**
     * Swaps pokemon in pokemonList of actors whenever they swap positions on
     * field (e.g. by 'Ally Switch'). Fixes issues with follow up switch responses.
     * 
     * Note that this is not synchronized with clients. It does not appear to be
     * an issue other than in triple battles. Although 'Ally Switch' appears to
     * cause issues in triples anyway (so I'll leave it at that for now).
     * 
     * @deprecated Fixed in Cobblemon 1.7
     */
    // @Inject(method = "sendUpdate", at = @At("HEAD"), remap = false)
    // private void injectSendUpdate(NetworkPacket<?> packet, CallbackInfo ci) {
    //     if(BattleState.findFirst((PokemonBattle)(Object)this) != null) {
    //         if(packet instanceof BattleSwapPokemonPacket swPacket) {
    //             if(this.getFormat().component2().getPokemonPerSide() < 3) {
    //                 var pnxB = swPacket.getPnx(); // positions have already been swapped (so this actually refers to the target)
    //                 var actorAndSlotB = this.getActorAndActiveSlotFromPNX(pnxB);
                    
    //                 var actor = actorAndSlotB.component1();
    //                 var pkmnB = actorAndSlotB.component2();
    //                 var pkmnA = (ActiveBattlePokemon)pkmnB.getAdjacentAllies().stream().findFirst().get();
    //                 var actorPkmn = actor.getPokemonList();
    //                 Collections.swap(actorPkmn, actorPkmn.indexOf(pkmnA.getBattlePokemon()), actorPkmn.indexOf(pkmnB.getBattlePokemon()));
    //                 // ModCommon.LOG.info(String.format("==> SWAP FIX: pnx: %s, %s <=> %s", pnxB, pkmnA.getBattlePokemon().getName().getString(), pkmnB.getBattlePokemon().getName().getString()));
    //             } else {
    //                 // Ally switch in triple battles kinda messes things up.
    //                 // Applying this 'fix' here does not help the cause.
    //                 // ModCommon.LOG.info("==> SWAP FIX SKIPPED (too many pokemon per side)");
    //             }
    //         }
    //     }
    // }
}
