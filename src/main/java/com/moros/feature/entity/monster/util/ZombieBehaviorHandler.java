package com.moros.feature.entity.monster.util;

import com.moros.foundation.tag.ModTags;
import com.moros.feature.entity.monster.goal.BreakBlockGoal;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Zombie;

public final class ZombieBehaviorHandler {
    private static final long BLOCK_MINING_PROGRESS_EXPIRATION_TICKS = 400L;
    private static final long CLEANUP_INTERVAL_TICKS = 100L;

    private ZombieBehaviorHandler() {}

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(ZombieBehaviorHandler::onTick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> onServerStop());
    }

    public static boolean isEnhancedZombie(Zombie zombie) {
        return zombie.getType().is(ModTags.EntityTypes.ENHANCED_ZOMBIES);
    }

    private static void onTick(MinecraftServer server) {
        long currentTick = server.overworld().getGameTime();
        if (BreakBlockGoal.MINING_PROGRESS.isEmpty() || currentTick % CLEANUP_INTERVAL_TICKS != 0L) {
            return;
        }
        for (Map.Entry<BlockTarget, MiningEntry> entry : BreakBlockGoal.MINING_PROGRESS.entrySet()) {
            if (currentTick - entry.getValue().lastUpdateTick() < BLOCK_MINING_PROGRESS_EXPIRATION_TICKS) {
                continue;
            }
            BlockTarget target = entry.getKey();
            MiningEntry miningEntry = entry.getValue();
            ServerLevel level = server.getLevel(target.dimension());
            if (level != null && miningEntry.getLastContributorId() != -1) {
                level.destroyBlockProgress(miningEntry.getLastContributorId(), target.pos(), -1);
            }
            BreakBlockGoal.MINING_PROGRESS.remove(target);
        }
    }
    
    private static void onServerStop() {
        BreakBlockGoal.MINING_PROGRESS.clear();
    }
}
