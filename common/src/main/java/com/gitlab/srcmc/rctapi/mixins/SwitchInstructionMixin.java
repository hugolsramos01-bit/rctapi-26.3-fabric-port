package com.gitlab.srcmc.rctapi.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.interpreter.instructions.SwitchInstruction;
import com.gitlab.srcmc.rctapi.api.ai.utils.BattleStates;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;

@Mixin(SwitchInstruction.class)
public abstract class SwitchInstructionMixin {
    @Shadow(remap = false)
    public abstract BattleMessage getPublicMessage();

    /**
     * Keep track of volatile effects and effects that are passed down on switch.
     */
    @Inject(method = "invoke", at = @At("RETURN"), remap = false)
    private void injectInvoke(PokemonBattle battle, CallbackInfo ci) {
        if(BattleState.findFirst(battle) != null) {
            var pnxAndUUID = this.getPublicMessage().pnxAndUuid(0);
            var actorAndPkmn = battle.getActorAndActiveSlotFromPNX(pnxAndUUID.component1());
            var pkmn = actorAndPkmn.component2();
            var target = this.getPublicMessage().battlePokemon(0, battle);

            if(pkmn.hasPokemon()) {
                BattleStates.get(battle).getPokemonState(pkmn.getBattlePokemon()).onSwitch(target);
            } else {
                // removes volatile effects if switched from dead
                BattleStates.get(battle).getPokemonState(target).onSwitch(target);
            }
        }
    }
}
