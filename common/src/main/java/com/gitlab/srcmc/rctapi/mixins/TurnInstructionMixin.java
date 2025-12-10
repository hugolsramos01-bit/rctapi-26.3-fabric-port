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
import com.cobblemon.mod.common.battles.interpreter.instructions.TurnInstruction;
import com.cobblemon.mod.common.net.messages.client.battle.BattleMakeChoicePacket;
import com.cobblemon.mod.common.util.LocalizationUtilsKt;
import com.gitlab.srcmc.rctapi.ModCommon;

import kotlin.Unit;
import net.minecraft.ChatFormatting;

@Mixin(TurnInstruction.class)
public abstract class TurnInstructionMixin {
    @Shadow(remap = false)
    public abstract BattleMessage getMessage();

    // DEBUG
    @Inject(method = "invoke", at = @At("HEAD"), remap = false, cancellable = true)
    private void inject$invoke(PokemonBattle battle, CallbackInfo ci) {
        
        try {
            // TODO maybe tell the client that the turn number has changed
            var turnNumber = Integer.parseInt(this.getMessage().argumentAt(0));
            ModCommon.LOG.info("SHOWDOWN: TURN INSTRUCTION: " + turnNumber); // DEBUG

            battle.dispatchGo(() -> {
                battle.sendToActors(new BattleMakeChoicePacket());
                battle.broadcastChatMessage(LocalizationUtilsKt.battleLang("turn", turnNumber).withStyle(ChatFormatting.AQUA));
                battle.turn(turnNumber);
                return Unit.INSTANCE;
            });
        } catch(NumberFormatException e) {
            ModCommon.LOG.warn(String.format("invalid turn number in battle message: %s", this.getMessage().argumentAt(0)));
        }

        ci.cancel();
    }
}
