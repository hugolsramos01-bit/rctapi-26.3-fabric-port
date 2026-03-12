package com.gitlab.srcmc.rctapi.fabric.client;

import com.gitlab.srcmc.rctapi.client.ModClient;

import net.fabricmc.api.ClientModInitializer;

public final class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModClient.init();
    }
}
