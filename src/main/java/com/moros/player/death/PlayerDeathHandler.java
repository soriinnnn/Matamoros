package com.moros.player.death;

import com.moros.config.ModConfig;
import com.moros.core.network.GlobalDeathSoundPayload;
import com.moros.core.world.WorldDeathData;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerDeathHandler {
    private PlayerDeathHandler() {}

    public static boolean isFirstDeath(ServerPlayer player) {
        return (player instanceof PlayerDeathAccess access && !access.matamoros$hasDiedBefore());
    }

    public static boolean shouldKeepInventory(ServerPlayer player) {
        if (isFirstDeath(player)) {
            return true;
        }
        return player.experienceLevel >= ModConfig.get().player.death.minLevelToKeepInventory;
    }

    public static void onPlayerDeath(ServerPlayer player) {
        if (isFirstDeath(player)) {
            return;
        }
        WorldDeathData data = WorldDeathData.get(player.serverLevel());
        data.incrementDeaths();
        playGlobalDeathSound(player, DeathSoundType.fromDeaths(data.getDeaths()));
    }

    private static void playGlobalDeathSound(ServerPlayer player, DeathSoundType soundType) {
        GlobalDeathSoundPayload payload = new GlobalDeathSoundPayload(soundType);
        for (ServerPlayer target : player.server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(target, payload);
        }
    }

    public static void handleDeath(ServerPlayer newPlayer, ServerPlayer oldPlayer, boolean keepEverything) {
        if (keepEverything) {
            return;
        }
        if (isFirstDeath(oldPlayer)) {
            handleFirstDeath(newPlayer, oldPlayer);
            return;
        }
        if (!shouldKeepInventory(oldPlayer)) {
            return;
        }
        handleDeath(newPlayer, oldPlayer);
    }
    
    private static void handleFirstDeath(ServerPlayer newPlayer, ServerPlayer oldPlayer) {
        if (newPlayer instanceof PlayerDeathAccess newAccess) {
            newAccess.matamoros$setDiedBefore(true);
        }
        newPlayer.getInventory().replaceWith(oldPlayer.getInventory());
        newPlayer.experienceLevel = oldPlayer.experienceLevel;
        newPlayer.totalExperience = oldPlayer.totalExperience;
        newPlayer.experienceProgress = oldPlayer.experienceProgress;
    }
    
    private static void handleDeath(ServerPlayer newPlayer, ServerPlayer oldPlayer) {
        newPlayer.getInventory().replaceWith(oldPlayer.getInventory());
        if (oldPlayer.experienceLevel <= ModConfig.get().player.death.xpLevelLossThreshold) {
            newPlayer.setExperienceLevels(0);
            newPlayer.experienceProgress = 0.0F;
            return;
        }
        newPlayer.setExperienceLevels(oldPlayer.experienceLevel - ModConfig.get().player.death.xpLevelLossAmount);
        newPlayer.experienceProgress = oldPlayer.experienceProgress;
    }
}
