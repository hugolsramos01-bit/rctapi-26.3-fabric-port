package com.gitlab.srcmc.rctapi.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.interpreter.instructions.MoveInstruction;
import com.gitlab.srcmc.rctapi.api.ai.utils.MoveType;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;

/**
 * Custom event for successful moves.
 * 
 * @see MoveType#handle(String, com.cobblemon.mod.common.battles.pokemon.BattlePokemon, com.cobblemon.mod.common.battles.pokemon.BattlePokemon)
 */
@Mixin(MoveInstruction.class)
public abstract class MoveInstructionMixin {
    @Shadow(remap = false)
    public abstract BattleMessage getMessage();

    @Inject(method = "invoke", at = @At("TAIL"), remap = false)
    private void injectInvoke(PokemonBattle battle, CallbackInfo ci) {
        if(BattleState.findFirst(battle) != null) {
            var message = this.getMessage();

            if(!message.hasOptionalArgument("still")) {
                var from = message.battlePokemon(0, battle);
                var to = message.battlePokemon(2, battle);
                var mv = message.argumentAt(1);

                if(from != null && to != null && mv != null) {
                    MoveType.handle(mv.toLowerCase().replaceAll("[^a-z0-9]", ""), from, to, !message.hasOptionalArgument("miss"));
                } else {
                    // ModCommon.LOG.warn("unexpected message: " + message.getRawMessage());
                }
            }
        }
    }
}
