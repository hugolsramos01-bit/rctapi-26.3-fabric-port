package com.gitlab.srcmc.rctapi.api.ai.config;

import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.api.ai.experimental.SelfdotGen5AI;
import com.gitlab.srcmc.rctapi.api.util.JTO;

public record SelfdotGen5AIConfig() {
    /**
     * Registers the json parser for this config type. Needs to be called as early as
     * possible (e.g. in {@link ModCommon#init()}).
     */
    public static void register() {
        JTO.registerParser("sd5", m -> new SelfdotGen5AI(), SelfdotGen5AIConfig::new, SelfdotGen5AIConfig.class);
    }
}
