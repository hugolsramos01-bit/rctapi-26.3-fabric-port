package com.gitlab.srcmc.rctapi.api.ai.config;

import com.cobblemon.mod.common.battles.ai.StrongBattleAI;
import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.util.JTO;

public record StrongBattleAIConfig(Integer skill) {
    private static final int DEFAULT_SKILL = 2;

    public StrongBattleAIConfig() {
        this(DEFAULT_SKILL);
    }

    public StrongBattleAIConfig {
        if(skill == null) skill = DEFAULT_SKILL;
    }

    /**
     * Registers the json parser for this config type. Needs to be called as early as
     * possible (e.g. in {@link ModCommon#init()}).
     */
    public static void register() {
        JTO.registerParser("cbl", m -> new StrongBattleAI(m.skill()), StrongBattleAIConfig::new, StrongBattleAIConfig.class);
    }
}
