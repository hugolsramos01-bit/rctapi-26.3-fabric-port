package com.gitlab.srcmc.rctapi.neoforge.client;

import com.gitlab.srcmc.rctapi.ModCommon;
import com.gitlab.srcmc.rctapi.client.ModClient;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = ModCommon.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeClient {
    public NeoForgeClient() {
        ModClient.init();
    }
}
