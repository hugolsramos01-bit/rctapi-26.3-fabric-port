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

import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Intrinsic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.cobblemon.mod.common.api.battles.model.actor.AIBattleActor;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.ShowdownActionRequest;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.ai.utils.AIBattleActorIdent;

import kotlin.Unit;

@Mixin(AIBattleActor.class)
@Implements(@Interface(iface = AIBattleActorIdent.class, prefix = "proxy$"))
public abstract class AIBattleActorMixin extends BattleActor {
    private HashSet<ShowdownActionRequest> requests = new HashSet<>();

    @Shadow(remap = false)
    public abstract void onChoiceRequested();

    public AIBattleActorMixin(UUID arg0, List<BattlePokemon> arg1) {
        super(arg0, arg1);
    }

    /**
     * Ignores choice requests if they have already been received
     * for the current ShowdownActionRequest instance. Otherwise
     * the ai ends up with multiple different responses for the
     * same request.
     * 
     * Invocation of onChoiceRequested is dispatched to the battle to
     * ensure active battle pokemon of ai battles actors are updated
     * before further requests are made (at least thats the idea).
     */
    @Intrinsic(displace = true)
    private void proxy$onChoiceRequested() {
        var request = this.getRequest();

        if(request != null) {
            if(this.requests.contains(request)) {
                ModCommon.LOG.warn("canceled duplicate choice request: " + request); // TODO: remove warn?
            } else {
                this.requests.add(request);
                this.battle.dispatchGo(() -> {
                    this.onChoiceRequested();
                    return Unit.INSTANCE;
                });
            }
        }
    }

    // @Inject(method = "onChoiceRequested", at = @At("HEAD"), remap = false, cancellable = true)
    // private void inject$onChoiceRequested(CallbackInfo ci) {
    //     var request = this.getRequest();

    //     if(request != null) {
    //         if(this.requests.contains(request)) {
    //             ModCommon.LOG.warn("canceled duplicate choice request: " + request); // TODO: remove warn?
    //             ci.cancel();
    //         } else {
    //             this.requests.add(request);
    //         }
    //     }
    // }
}
