package com.moros.client;

import com.moros.client.input.AutoMiningHandler;
import com.moros.client.item.ModItemsClient;
import com.moros.client.network.ModPacketsClient;
import com.moros.client.particle.ModParticleProviders;
import com.moros.client.renderer.ModRenderers;
import com.moros.client.screen.ModScreens;
import com.moros.client.world.UnderworldDimensionEffects;
import com.moros.client.world.portal.PortalOverlayState;
import net.fabricmc.api.ClientModInitializer;

public class Matamoros implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModItemsClient.initialize();
        ModRenderers.initialize();
        ModScreens.initialize();
        ModParticleProviders.initialize();
        ModPacketsClient.initialize();
        UnderworldDimensionEffects.initialize();
        PortalOverlayState.initialize();
        AutoMiningHandler.initialize();
        com.moros.Matamoros.LOGGER.info("Initialized client");
    }
}
