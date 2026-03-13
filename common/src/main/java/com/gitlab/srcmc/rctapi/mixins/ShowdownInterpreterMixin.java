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

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.ShowdownInterpreter;
import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;

@Mixin(value = ShowdownInterpreter.class, priority = 7777)
public abstract class ShowdownInterpreterMixin {
    @Shadow(remap = false)
    public abstract void interpret(PokemonBattle battle, String message);

    /**
     * EXPERIMENTAL: Ran into issues where messages from showdown did get interpreted
     * in the correct order but ended up getting executed in a different order on the
     * server (tested by logging the arrival of messages here and the execution in
     * InstrutionSet#execute). To be more precise in rare circumstances the InstructionSet
     * for the update instruction containing 'upkeep' was executed after the following
     * update instruction containing 'turn'.
     * 
     * The exact conditions to trigger this are unclear as it was required to repeat the
     * same test scenario countless times for it to seemingly occurr randomly. Yet it
     * appears to be related to trainer pokemon that were switched in getting knocked
     * out immediately (the most common scenario this issue was reported for). As this
     * will request another switch from the trainer.
     * 
     * It is not entirely clear how these two things are related to each other but the
     * only potential point of failure I could make out was somewhere inbetween the
     * handlers getting scheduled for execution on the server and them actually being
     * executed (i.e. runOnServer() which invokes server.execute()).
     * 
     * In practice this method is only invoked on the servers main-thread anyway so the
     * expected behaviour would be for the scheduled handlers to be executed immediately.
     * Output logs from several tests have shown otherwise.
     * 
     * To circumvent this issue the handlers are still scheduled to be executed on the
     * server but maintained in a custom (thread-safe) queue. It is unclear how this will
     * affect other battle formats (e.g. PvP) or battles from trainer systems of other
     * mods. For this reason this change is restricted to battles started by rctapi only.
     */
    @Inject(method = "interpretMessage", at = @At("HEAD"), remap = false, cancellable = true)
    private void inject$interpretMessage(UUID battleId, String message, CallbackInfo ci) {
        var battle = BattleRegistry.getBattle(battleId);

        if(battle != null && BattleState.findFirst(battle) != null) {
            // Check key map and use function if matching
            if(message.startsWith("{\"winner\":\"")) {
                // The post-win message is something we don't care about just yet. It's basically a summary of what happened in the battle.
                // Check /docs/example-post-win-message.json for its format.
                ci.cancel();
            } else {
                battle.getShowdownMessages().add(message);
                ModCommon.SERVER_TASKS.register(() -> this.interpret(battle, message)); // custom queue of tasks that are executed on the server each tick
                ci.cancel();
            }
        }
    }
}
