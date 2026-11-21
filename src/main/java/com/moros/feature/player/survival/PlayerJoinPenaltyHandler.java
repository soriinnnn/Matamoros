package com.moros.feature.player.survival;

import com.moros.mixin.entity.ServerPlayerAccessor;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerJoinPenaltyHandler {
    private static final Map<UUID, Integer> PENDING_PLAYERS = new ConcurrentHashMap<>();
    private static final int PENALTY_FALLBACK_TICKS = 60;
    private static final int PENALTY_DURATION_TICKS = 100;
    
    private PlayerJoinPenaltyHandler() {}
    
    public static void initialize() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> removePlayer(handler.getPlayer()));
        ServerTickEvents.END_SERVER_TICK.register(PlayerJoinPenaltyHandler::tick);
    }

    public static void tick(MinecraftServer server) {
        if (PENDING_PLAYERS.isEmpty()) {
            return;
        }
        for (UUID uuid : PENDING_PLAYERS.keySet()) {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player == null) {
                PENDING_PLAYERS.remove(uuid);
                continue;
            }
            int ticks = PENDING_PLAYERS.get(uuid) + 1;
            if (ticks < PENALTY_FALLBACK_TICKS) {
                PENDING_PLAYERS.put(uuid, ticks);
            }
            else {
                PENDING_PLAYERS.remove(uuid);
                applyPenalty(player);
            }
        }
    }

    public static void addPlayer(ServerPlayer player) {
        if (player == null || !PlayerJoinHandler.hasJoinedBefore(player)) {
            return;
        }
        PENDING_PLAYERS.put(player.getUUID(), 0);
    }

    public static void removePlayer(ServerPlayer player) {
        if (player != null) {
            PENDING_PLAYERS.remove(player.getUUID());
        }
    }

    public static void playerReady(ServerPlayer player) {
        if (player == null || PENDING_PLAYERS.remove(player.getUUID()) == null) {
            return;
        }
        applyPenalty(player);
    }

    private static void applyPenalty(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, PENALTY_DURATION_TICKS, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, PENALTY_DURATION_TICKS, 3, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, PENALTY_DURATION_TICKS, 3, false, false, false));

        if (player instanceof ServerPlayerAccessor accessor) {
            accessor.matamoros$setSpawnInvulnerableTime(0);
        }
        player.invulnerableTime = 0;
        
        if (player.getHealth() > 1.0F) {
            player.hurt(player.damageSources().starve(), 1.0F);
        }
    }
}
