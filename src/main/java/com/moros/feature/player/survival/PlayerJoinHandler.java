package com.moros.feature.player.survival;

import com.moros.feature.player.death.PlayerDeathScoreboardHandler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerJoinHandler {
    private PlayerJoinHandler() {}

    public static void initialize() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> join(handler.getPlayer()));
    }

    public static boolean hasJoinedBefore(ServerPlayer player) {
        return (player instanceof PlayerFirstJoinAccess access && access.matamoros$hasJoinedBefore());
    }

    private static void join(ServerPlayer player) {
        PlayerJoinPenaltyHandler.addPlayer(player);
        PlayerDeathScoreboardHandler.onPlayerJoin(player);
        if (!(player instanceof PlayerFirstJoinAccess access) || hasJoinedBefore(player)) {
            return;
        }
        access.matamoros$setJoinedBefore(true);
        PlayerSaturationHandler.applyFirstJoinSaturation(player);
    }
}
