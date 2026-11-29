package com.moros.feature.player.death;

import com.moros.config.ModConfig;
import com.moros.config.PlayerConfig;
import com.moros.core.network.GlobalDeathSoundPayload;
import com.moros.feature.player.survival.PlayerSaturationHandler;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class PlayerDeathHandler {
    private PlayerDeathHandler() {}

    public static void initialize() {
        ServerPlayerEvents.AFTER_RESPAWN.register(PlayerDeathHandler::onAfterRespawn);
    }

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
        DeathSoundType type = DeathSoundType.fromDeaths(data.getDeaths());
        if (!data.isDragonKilled() || type == DeathSoundType.ENDER_MAN) {
            playGlobalDeathSound(player, type);
        }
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

    private static void onAfterRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean isAlive) {
        if (isAlive) {
            return;
        }
        PlayerConfig.Death config = ModConfig.get().player.death;
        if (!config.respawnBuffEnabled || newPlayer.experienceLevel != 0 || newPlayer.totalExperience != 0) {
            return;
        }
        newPlayer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, config.respawnBuffDurationTicks, 2));
        newPlayer.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, config.respawnBuffDurationTicks, 2));
        newPlayer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, config.respawnBuffDurationTicks, 0));
        if (!PlayerSaturationHandler.isInitialSaturationActive(newPlayer)) {
            newPlayer.addEffect(new MobEffectInstance(MobEffects.SATURATION, config.respawnBuffDurationTicks, 0));
        }
    }
}
