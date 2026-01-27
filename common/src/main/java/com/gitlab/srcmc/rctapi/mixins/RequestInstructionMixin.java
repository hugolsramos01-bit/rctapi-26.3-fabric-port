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
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleStates;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;

@Mixin(RequestInstruction.class)
public abstract class RequestInstructionMixin {
    @Shadow(remap = false)
    public abstract BattleMessage getMessage();

    @Shadow(remap = false)
    public abstract BattleActor getBattleActor();

    /**
     * Resets actor related states for the next request.
     */
    @Inject(method = "invoke", at = @At("HEAD"), remap = false)
    private void inject$invoke(PokemonBattle battle, CallbackInfo ci) {
        if(BattleState.findFirst(battle) != null) {
            BattleStates.get(battle).getActorState(this.getBattleActor()).nextRequest();
        }
    }
}
