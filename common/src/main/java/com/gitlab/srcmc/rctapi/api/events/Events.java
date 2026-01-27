package com.gitlab.srcmc.rctapi.api.events;

import java.util.Map;

import com.gitlab.srcmc.rctapi.api.battle.BattleManager;
import com.gitlab.srcmc.rctapi.api.battle.BattleState;
import com.gitlab.srcmc.rctapi.api.trainer.Trainer;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerRegistry;

/**
 * Provides access to all {@link EventType}s defined by this api.
 */
public final class Events {
    /**
     * Fired whenever a {@link Trainer} is registred to a {@link TrainerRegistry}.
     */
    public static final EventType<Map.Entry<String,Trainer>> TRAINER_REGISTRED = new EventType<>();

    /**
     * Fired whenever a {@link Trainer} is unregistered from a {@link TrainerRegistry}.
     */
    public static final EventType<Map.Entry<String,Trainer>> TRAINER_UNREGISTRED = new EventType<>();

    /**
     * Fired whenever a battle was successfully started with a {@link BattleManager}.
     */
    public static final EventType<BattleState> BATTLE_STARTED = new EventType<>();

    /**
     * Fired whenever a battle, that previously has been started with a {@link
     * BattleManager}, has ended.
     */
    public static final EventType<BattleState> BATTLE_ENDED = new EventType<>();

    // no instances of this class
    private Events() {}
}
