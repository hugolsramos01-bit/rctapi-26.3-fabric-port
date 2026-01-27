package com.gitlab.srcmc.rctapi.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.interpreter.instructions.TransformInstruction;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleStates;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;

@Mixin(TransformInstruction.class)
public abstract class TransformInstructionMixin {
    @Shadow(remap = false)
    public abstract BattleMessage getMessage();

    /**
     * Creates and stores all properties for a transformation
     * target (i.e. from Dittos transform).
     */
    @Inject(method = "invoke", at = @At("TAIL"), remap = false)
    private void injectInvoke(PokemonBattle battle, CallbackInfo ci) {
        if(BattleState.findFirst(battle) != null) {
            var pkmn = this.getMessage().battlePokemon(0, battle);
            var target = this.getMessage().battlePokemon(1, battle);
            BattleStates.get(battle).getPokemonState(pkmn).setTransformation(target);
        }
    }
}
