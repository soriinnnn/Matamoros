package com.moros.monster.util;

import com.moros.core.entity.ModEntities;
import com.moros.monster.goal.BreakBlockGoal;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;

public final class ZombieBehaviorHandler {
    private static final long BLOCK_MINING_PROGRESS_EXPIRATION_TICKS = 400L;
    private static final long CLEANUP_INTERVAL_TICKS = 100L;

    private ZombieBehaviorHandler() {}

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> onTick(server.overworld().getGameTime()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> onServerStop());
    }

    public static boolean isEnhancedZombie(Zombie zombie) {
        EntityType<?> type = zombie.getType();
        return type == EntityType.ZOMBIE
                || type == EntityType.HUSK
                || type == EntityType.ZOMBIE_VILLAGER
                || type == ModEntities.REVENANT
                || type == ModEntities.GHOUL;
    }

    private static void onTick(long currentTick) {
        if (BreakBlockGoal.MINING_PROGRESS.isEmpty() || currentTick % CLEANUP_INTERVAL_TICKS != 0L) {
            return;
        }
        BreakBlockGoal.MINING_PROGRESS.entrySet().removeIf(entry -> currentTick - entry.getValue().lastUpdateTick() >= BLOCK_MINING_PROGRESS_EXPIRATION_TICKS);
    }
    
    private static void onServerStop() {
        BreakBlockGoal.MINING_PROGRESS.clear();
    }
}
