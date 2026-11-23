package com.moros.feature.player.sleep;

import com.moros.config.ModConfig;
import com.moros.feature.entity.animal.aging.AnimalCatchUpHandler;
import com.moros.feature.farming.beehive.BeehiveCatchUpHandler;
import com.moros.feature.farming.crop.crop.CropCatchUpHandler;
import com.moros.feature.workstation.brewing.BrewingCatchUpHandler;
import com.moros.feature.workstation.furnace.FurnaceCatchUpHandler;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.copper.CopperCatchUpHandler;
import com.moros.mixin.world.ChunkMapAccessor;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public final class SleepCatchUpHandler {
    private SleepCatchUpHandler() {}
    
    public static long getAfterSleepTime(Level level) {
        long dayTime = level.getDayTime();
        long wakeUpTime = Math.clamp(ModConfig.get().player.sleep.wakeUpTime, 0, TimeHelper.TICKS_PER_DAY);
        long dayStart = dayTime - (dayTime % TimeHelper.TICKS_PER_DAY);
        long targetTime = dayStart + wakeUpTime;
        if (targetTime <= dayTime) {
            targetTime += TimeHelper.TICKS_PER_DAY;
        }
        return targetTime;
    }
    
    public static void onPlayerSleep(ServerLevel level, long sleepTime) {
        if (sleepTime <= 0) {
            return;
        }
        Iterable<ChunkHolder> holders = ((ChunkMapAccessor) level.getChunkSource().chunkMap).matamoros$getChunks();
        for (ChunkHolder holder : holders) {
            LevelChunk chunk = holder.getTickingChunk();
            if (chunk == null) {
                continue;
            }
            FurnaceCatchUpHandler.onPlayerSleep(level, chunk, sleepTime);
            BrewingCatchUpHandler.onPlayerSleep(level, chunk, sleepTime);
            CropCatchUpHandler.onPlayerSleep(level, chunk, sleepTime);
            BeehiveCatchUpHandler.onPlayerSleep(level, chunk, sleepTime);
            CopperCatchUpHandler.onPlayerSleep(level, chunk, sleepTime);
        }
        AnimalCatchUpHandler.onPlayerSleep(level, sleepTime);
    }
}
