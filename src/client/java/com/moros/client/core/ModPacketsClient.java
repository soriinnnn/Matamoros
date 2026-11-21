package com.moros.client.core;

import com.moros.client.feature.DeathSoundPlayer;
import com.moros.client.feature.world.moon.MoonRendererHelper;
import com.moros.core.network.GlobalDeathSoundPayload;
import com.moros.core.network.IllnessSyncPayload;
import com.moros.core.network.SyncMoonPhasePayload;
import com.moros.feature.entity.animal.health.AnimalHealthAccess;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

public final class ModPacketsClient {
    private ModPacketsClient() {}

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(IllnessSyncPayload.TYPE, ModPacketsClient::handleIllnessSync);
        ClientPlayNetworking.registerGlobalReceiver(GlobalDeathSoundPayload.TYPE, ModPacketsClient::handleGlobalDeathSound);
        ClientPlayNetworking.registerGlobalReceiver(SyncMoonPhasePayload.TYPE, ModPacketsClient::handleSyncMoonPhase);
    }

    private static void handleIllnessSync(IllnessSyncPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            ClientLevel level = context.client().level;
            if (level == null) {
                return;
            }
            Entity entity = level.getEntity(payload.entityId());
            if (entity instanceof AnimalHealthAccess access) {
                access.matamoros$setIll(payload.isIll());
            }
        });
    }

    private static void handleGlobalDeathSound(GlobalDeathSoundPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            DeathSoundPlayer.play(payload.soundType(), context.client().getSoundManager());
        });
    }

    private static void handleSyncMoonPhase(SyncMoonPhasePayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            MoonRendererHelper.setMoonPhase(payload.phase());
        });
    }
}
