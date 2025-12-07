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

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.interpreter.instructions.RequestInstruction;
import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleStates;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;

@Mixin(RequestInstruction.class)
public abstract class RequestInstructionMixin {
    @Shadow(remap = false)
    public abstract BattleMessage getMessage();

    @Shadow(remap = false)
    public abstract BattleActor getBattleActor();

    /**
     * Resets some actor related states for the next request. (deprecated?)
     */
    @Inject(method = "invoke", at = @At("HEAD"), remap = false, cancellable = true)
    private void inject$invoke(PokemonBattle battle, CallbackInfo ci) {
        if(BattleState.findFirst(battle) != null) {
            ModCommon.LOG.info("REQUEST INSTRUCTION: " + this.getBattleActor().getName().getString() + " ->\n" + this.getMessage().getRawMessage());

            // reset responses
            BattleStates.get(battle).getActorState(this.getBattleActor()).nextRequest();

            // battle.log("Request Instruction");

            // if(this.getMessage().getRawMessage().contains("teamPreview")) {
            //     ci.cancel();
            //     return;
            // }

            // // Parse Json message and update state info for actor
            // var request = BattleRegistry.INSTANCE.getGson().fromJson(this.getMessage().getRawMessage().split("\\|request\\|")[1], ShowdownActionRequest.class);
            // var battleActor = this.getBattleActor();
            // request.sanitize(battle, battleActor);

            // battle.dispatchGo(() -> {
            //     // This request won't be acted on until the start of next turn
            //     battleActor.sendUpdate(new BattleQueueRequestPacket(request));
            //     battleActor.setRequest(request);
            //     battleActor.getResponses().clear();

            //     // We need to send this out because 'upkeep' isn't received until the request is handled since the turn won't swap
            //     if(request.getForceSwitch().contains(true)) {
            //         battle.doWhenClear(() -> {
            //             battleActor.setMustChoose(true);
            //             battleActor.sendUpdate(new BattleMakeChoicePacket());
            //             return Unit.INSTANCE;
            //         });
            //     }

            //     return Unit.INSTANCE;
            // });

            // ci.cancel();
        }
    }
}
