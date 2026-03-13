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
import com.gitlab.srcmc.rctapi.api.ai.utils.AIBattleActorIdent;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;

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
     * Runs another check for input dispatch after ai made a choice.
     */
    @Intrinsic(displace = true)
    public void proxy$onChoiceRequested() {
        if(BattleState.findFirst(this.battle) != null) {
            var request = this.getRequest();

            if(request != null) {
                if(this.requests.add(request)) {
                    this.onChoiceRequested();
                } else {
                    // ModCommon.LOG.warn("canceled duplicate choice request: " + request);
                    this.setMustChoose(request != null && !request.getWait() && this.getResponses().isEmpty());
                    this.battle.checkForInputDispatch();
                }
            }
        } else {
            this.onChoiceRequested(); // base Cobblemon implementation
        }
    }
}
