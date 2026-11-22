package com.moros.feature.entity.animal.aging;

import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.chunk.ChunkTimeTracker;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

public final class AnimalCatchUpHandler {
    private AnimalCatchUpHandler() {}

    public static void onChunkTick(ServerLevel level, LevelChunk chunk) {
        long lastTick = ((ChunkTimeTracker) chunk).matamoros$getLastTickTime();
        if (lastTick <= 0 || !ModConfig.get().animals.distantAnimalAging) {
            return;
        }
        long elapsedTicks = level.getGameTime() - lastTick;
        long minTicks = TimeHelper.secondsToTicks(ModConfig.get().animals.minDistantAnimalCatchUpSeconds);
        if (elapsedTicks < minTicks) {
            return;
        }
        long maxTicks = TimeHelper.daysToTicks(ModConfig.get().animals.maxDistantAnimalCatchUpDays);
        applyCatchUp(level, chunk, Math.min(elapsedTicks, maxTicks));
    }

    private static void applyCatchUp(ServerLevel level, LevelChunk chunk, long elapsedTicks) {
        List<AgeableMob> mobs = getAgeableMobs(level, chunk);
        for (AgeableMob mob : mobs) {
            int newAge = advanceAge(mob.getAge(), elapsedTicks);
            if (newAge != mob.getAge()) {
                mob.setAge(newAge);
            }
        }
    }
    
    private static List<AgeableMob> getAgeableMobs(ServerLevel level, LevelChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        AABB box = new AABB(
            chunkPos.getMinBlockX(), 
            level.getMinBuildHeight(), 
            chunkPos.getMinBlockZ(), 
            chunkPos.getMaxBlockX() + 1.0D, 
            level.getMaxBuildHeight(), 
            chunkPos.getMaxBlockZ() + 1.0D
        );
        return level.getEntitiesOfClass(AgeableMob.class, box, mob -> chunkPos.equals(mob.chunkPosition()));
    }

    private static int advanceAge(int age, long elapsed) {
        if (age < 0) return (int) Math.min(0, age + elapsed);
        if (age > 0) return (int) Math.max(0, age - elapsed);
        return 0;
    }
}
