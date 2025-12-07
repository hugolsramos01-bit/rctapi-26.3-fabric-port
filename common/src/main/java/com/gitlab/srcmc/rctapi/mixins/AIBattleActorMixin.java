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

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cobblemon.mod.common.api.battles.model.actor.AIBattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.net.NetworkPacket;
import com.cobblemon.mod.common.battles.ShowdownActionRequest;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.net.messages.client.battle.BattleQueueRequestPacket;
import com.gitlab.srcmc.rctapi.ModCommon;

@Mixin(AIBattleActor.class)
public abstract class AIBattleActorMixin extends BattleActor {
    private HashSet<ShowdownActionRequest> requests = new HashSet<>();

    public AIBattleActorMixin(UUID arg0, List<BattlePokemon> arg1) {
        super(arg0, arg1);
    }

    /**
     * Ignores choice requests if they have already been received
     * for the current ShowdownActionRequest instance. Otherwise
     * the ai ends up with multiple different responses for the
     * same request.
     */
    @Inject(method = "onChoiceRequested", at = @At("HEAD"), remap = false, cancellable = true)
    private void inject$onChoiceRequested(CallbackInfo ci) {
        var self = (AIBattleActor)(Object)this;
        var request = this.getRequest();

        if(request != null) {
            ModCommon.LOG.info("CHOICE REQUESTED FOR: " + self.getName().getString() + ", " + self.getRequest() + ", duplicate: " + this.requests.contains(request));

            if(this.requests.contains(request)) {
                ModCommon.LOG.warn("canceled duplicate choice request: " + request);
                ci.cancel();
            } else {
                this.requests.add(request);
            }
        }
    }

    @Inject(method = "sendUpdate", at = @At("TAIL"), remap = false)
    private void inject$sendUpdate(NetworkPacket<?> packet, CallbackInfo ci) {
        if(packet instanceof BattleQueueRequestPacket) {
            ModCommon.LOG.info("REQUEST PACKET QUEUED: " + this.getRequest());
        }
    }
}
