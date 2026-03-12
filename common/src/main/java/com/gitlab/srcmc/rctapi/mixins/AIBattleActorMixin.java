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
