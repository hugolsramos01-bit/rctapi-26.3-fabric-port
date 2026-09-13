package com.gitlab.srcmc.rctapi.api.util;

import com.gitlab.srcmc.rctapi.api.ai.utils.BattleScript;
import com.gitlab.srcmc.rctapi.api.models.HeldItemsModel;
import com.google.gson.GsonBuilder;

public class GsonUtil {
    /**
     * Constructs a new {@link GsonBuilder} that is preconfigured with type adapters for
     * classes provided by this api.
     * 
     * @return Configured {@link GsonBuilder}
     * @see Text.Deserializer
     */
    public static GsonBuilder gsonBuilder() {
        return configureGsonBuilder(new GsonBuilder());
    }
    
    /**
     * Configures type adapters for a {@link GsonBuilder} for classes provided by this
     * api.
     * 
     * @param builder {@link GsonBuilder} to configure.
     * @return Configured {@link GsonBuilder}
     * @see Text.Deserializer
     */
    public static GsonBuilder configureGsonBuilder(GsonBuilder builder) {
        return builder
            .registerTypeAdapter(Text.class, new Text.Deserializer())
            .registerTypeAdapter(BattleScript.Action.class, new BattleScript.ActionDeserializer())
            .registerTypeAdapter(HeldItemsModel.class, new HeldItemsModel.Deserializer());
    }
}
