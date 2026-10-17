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
import java.util.Objects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.dispatch.InstructionSet;
import com.cobblemon.mod.common.battles.interpreter.instructions.FailInstruction;
import com.cobblemon.mod.common.battles.interpreter.instructions.MissInstruction;
import com.cobblemon.mod.common.battles.interpreter.instructions.MoveInstruction;
import com.gitlab.srcmc.rctapi.api.ai.utils.MoveType;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;
import com.google.common.collect.Streams;

/**
 * Custom event for successful moves.
 * 
 * @see MoveType#handle(String, com.cobblemon.mod.common.battles.pokemon.BattlePokemon, com.cobblemon.mod.common.battles.pokemon.BattlePokemon)
 */
@Mixin(MoveInstruction.class)
public abstract class MoveInstructionMixin {
    @Shadow(remap = false)
    public abstract BattleMessage getMessage();

    @Shadow(remap = false)
    public abstract List<String> getSpreadTargets();

    @Shadow(remap = false)
    public abstract InstructionSet getInstructionSet();

    @Inject(method = "invoke", at = @At("TAIL"), remap = false)
    private void injectInvoke(PokemonBattle battle, CallbackInfo ci) {
        if(BattleState.findFirst(battle) != null) {
            var message = this.getMessage();

            if(!message.hasOptionalArgument("still")) {
                var from = message.battlePokemon(0, battle);
                var to = message.battlePokemon(2, battle);
                var mv = message.argumentAt(1);

                if(from != null && mv != null && (to != null || !this.getSpreadTargets().isEmpty())) {
                    var targets = this.getSpreadTargets().isEmpty()
                        ? List.of(to)
                        : Streams.stream(battle.getActivePokemon())
                            .filter(active -> this.getSpreadTargets().contains(active.getPNX()))
                            .map(ActiveBattlePokemon::getBattlePokemon)
                            .filter(Objects::nonNull)
                            .distinct()
                            .toList();

                    var causedBy = this.getInstructionSet().findInstructionsCausedBy((MoveInstruction)(Object)this);
                    var missTargets = causedBy.stream()
                        .filter(MissInstruction.class::isInstance)
                        .map(MissInstruction.class::cast)
                        .map(MissInstruction::getTarget)
                        .filter(Objects::nonNull)
                        .toList();
                    var failInstructions = causedBy.stream()
                        .filter(FailInstruction.class::isInstance)
                        .map(FailInstruction.class::cast)
                        .toList();
                    var failTargets = failInstructions.stream()
                        .map(FailInstruction::getTarget)
                        .filter(Objects::nonNull)
                        .toList();
                    var moveFailed = failInstructions.stream()
                        .anyMatch(fail -> fail.getTarget() == null || fail.getTarget().equals(from));

                    var moveId = mv.toLowerCase().replaceAll("[^a-z0-9]", "");
                    for(var target : targets) {
                        var hit = !moveFailed && !missTargets.contains(target) && !failTargets.contains(target);
                        MoveType.handle(moveId, from, target, hit);
                    }
                } else {
                    // ModCommon.LOG.warn("unexpected message: " + message.getRawMessage());
                }
            }
        }
    }
}
