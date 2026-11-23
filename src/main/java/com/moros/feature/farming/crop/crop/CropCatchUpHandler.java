package com.moros.feature.farming.crop.crop;

import com.moros.config.ModConfig;
import com.moros.core.tag.ModTags;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.chunk.ChunkTimeTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class CropCatchUpHandler {
    private static final int MAX_ATTEMPTS_PER_BLOCK = 256;
    private static final int BLOCKS_PER_SECTION = 4096;

    private CropCatchUpHandler() {}
    
    public static void onChunkTick(ServerLevel level, LevelChunk chunk) {
        long lastTick = ((ChunkTimeTracker) chunk).matamoros$getLastTickTime();
        if (lastTick <= 0 || !ModConfig.get().world.catchUp.crops.enabled) {
            return;
        }
        long elapsedTicks = level.getGameTime() - lastTick;
        long minTicks = TimeHelper.secondsToTicks(ModConfig.get().world.catchUp.crops.minSeconds);
        if (elapsedTicks < minTicks) {
            return;
        }
        long maxTicks = TimeHelper.daysToTicks(ModConfig.get().world.catchUp.crops.maxDays);
        applyCatchUp(level, chunk, Math.min(elapsedTicks, maxTicks));
    }

    public static void onPlayerSleep(ServerLevel level, LevelChunk chunk, long sleepTime) {
        if (!ModConfig.get().world.catchUp.crops.enabled) {
            return;
        }
        applyCatchUp(level, chunk, sleepTime);
    }

    private static void applyCatchUp(ServerLevel level, LevelChunk chunk, long elapsedTicks) {
        int randomTickSpeed = level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING);
        if (randomTickSpeed <= 0) {
            return;
        }
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = sections.length - 1; i >= 0; i--) {
            LevelChunkSection section = sections[i];
            if (!hasGrowableBlocks(section)) {
                continue;
            }
            int minY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            catchUpSection(level, chunk.getPos(), section, minY, elapsedTicks, randomTickSpeed);
        }
    }

    private static boolean isCatchUpCrop(BlockState state) {
        return state.is(ModTags.Blocks.DISTANT_CATCH_UP_CROPS);
    }

    private static boolean hasGrowableBlocks(LevelChunkSection section) {
        return section != null && !section.hasOnlyAir() && section.isRandomlyTickingBlocks() && section.maybeHas(CropCatchUpHandler::isCatchUpCrop);
    }
    
    private static void catchUpSection(ServerLevel level, ChunkPos chunkPos, LevelChunkSection section, int minY, long elapsedTicks, int randomTickSpeed) {
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = SectionPos.SECTION_SIZE - 1; y >= 0; y--) {
            for (int z = 0; z < SectionPos.SECTION_SIZE; z++) {
                for (int x = 0; x < SectionPos.SECTION_SIZE; x++) {
                    BlockState state = section.getBlockState(x, y, z);
                    if (!isCatchUpCrop(state)) {
                        continue;
                    }
                    long attempts = getGrowAttempts(elapsedTicks, randomTickSpeed, level.random);
                    if (attempts <= 0) {
                        continue;
                    }
                    pos.set(minX + x, minY + y, minZ + z);
                    simulateCropGrowth(level, pos.immutable(), attempts, level.random);
                }
            }
        }
    }

    private static long getGrowAttempts(long elapsedTicks, long randomTickSpeed, RandomSource random) {
        double expected = (double) elapsedTicks * randomTickSpeed / BLOCKS_PER_SECTION;
        long attempts = (long) expected;
        if (random.nextDouble() < expected - attempts) {
            attempts++;
        }
        return Math.min(attempts, MAX_ATTEMPTS_PER_BLOCK);
    }

    private static void simulateCropGrowth(ServerLevel level, BlockPos pos, long attempts, RandomSource random) {
        for (long i = 0; i < attempts; i++) {
            BlockState state = level.getBlockState(pos);
            if (!isCatchUpCrop(state) || CropGrowthHelper.isGrowthComplete(pos, state, level)) {
                break;
            }
            state.randomTick(level, pos, random);
        }
    }
}
