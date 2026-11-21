package com.moros.client;

import com.moros.client.feature.AutoMiningHandler;
import com.moros.client.core.ModItemsClient;
import com.moros.client.core.ModPacketsClient;
import com.moros.client.core.ModParticleProviders;
import com.moros.client.feature.render.ModRenderers;
import com.moros.client.feature.screen.ModScreens;
import com.moros.client.feature.world.UnderworldDimensionEffects;
import com.moros.client.feature.world.portal.PortalOverlayState;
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
