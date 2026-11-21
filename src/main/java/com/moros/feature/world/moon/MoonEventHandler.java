package com.moros.feature.world.moon;

import com.moros.feature.world.TimeHelper;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public final class MoonEventHandler {
    public MoonEventHandler() {}

    public static void initialize() {
        ServerTickEvents.END_WORLD_TICK.register(MoonEventHandler::onTick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onJoin(handler.getPlayer()));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> onWorldChange(player, destination));
    }

    private static void onTick(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        MoonSavedData.get(level).update(level);
        BloodMoonHandler.onTick(level);
        BlueMoonHandler.onTick(level);
    }

    public static void onSpawn(Mob mob, ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (mob instanceof Monster monster) {
            BloodMoonHandler.onSpawn(monster, level);
            FullMoonHandler.onSpawn(monster, level);
            NewMoonHandler.onSpawn(monster, level);
        }
    }

    private static void onJoin(ServerPlayer player) {
        MoonSavedData.get(player.serverLevel()).syncToPlayer(player);
    }
    
    private static void onWorldChange(ServerPlayer player, ServerLevel destination) {
        if (destination.dimension() == Level.OVERWORLD) {
            MoonSavedData.get(destination).syncToPlayer(player);
        }
    }
}
