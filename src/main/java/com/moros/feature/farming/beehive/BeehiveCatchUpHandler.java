package com.moros.feature.farming.beehive;

import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.chunk.ChunkTimeTracker;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public final class BeehiveCatchUpHandler {
    private BeehiveCatchUpHandler() {}

    public static void onChunkTick(ServerLevel level, LevelChunk chunk) {
        long lastTick = ((ChunkTimeTracker) chunk).matamoros$getLastTickTime();
        if (lastTick <= 0 || !ModConfig.get().animals.distantBeehiveCatchUp) {
            return;
        }
        long elapsedTicks = level.getGameTime() - lastTick;
        long minTicks = TimeHelper.secondsToTicks(ModConfig.get().animals.minDistantBeehiveCatchUpSeconds);
        if (elapsedTicks < minTicks) {
            return;
        }
        long maxTicks = TimeHelper.daysToTicks(ModConfig.get().animals.maxDistantBeehiveCatchUpDays);
        applyCatchUp(level, chunk, Math.min(elapsedTicks, maxTicks));
    }

    private static void applyCatchUp(ServerLevel level, LevelChunk chunk, long elapsedTicks) {
        List<BeehiveBlockEntity> hives = new ArrayList<>();
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (blockEntity instanceof BeehiveBlockEntity hive) {
                hives.add(hive);
            }
        }
        for (BeehiveBlockEntity hive : hives) {
            simulateBeehive(level, hive, elapsedTicks);
        }
    }

    private static void simulateBeehive(ServerLevel level, BeehiveBlockEntity hive, long elapsedTicks) {
        if (hive.isEmpty()) {
            return;
        }
        BeehiveCatchUpAccess access = (BeehiveCatchUpAccess) hive;
        access.matamoros$fastForward((int) Math.min(elapsedTicks, Integer.MAX_VALUE));
        BlockPos pos = hive.getBlockPos();
        BeehiveBlockEntity.serverTick(level, pos, level.getBlockState(pos), hive);
    }
}
