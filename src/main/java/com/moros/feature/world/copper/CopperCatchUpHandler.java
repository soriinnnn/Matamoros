package com.moros.feature.world.copper;

import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.chunk.ChunkTimeTracker;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class CopperCatchUpHandler {
    private static final int MAX_ATTEMPTS_PER_BLOCK = 256;
    private static final int BLOCKS_PER_SECTION = 4096;

    private CopperCatchUpHandler() {}

    public static void onChunkTick(ServerLevel level, LevelChunk chunk) {
        long lastTick = ((ChunkTimeTracker) chunk).matamoros$getLastTickTime();
        if (lastTick <= 0 || !ModConfig.get().world.catchUp.copper.enabled) {
            return;
        }
        long elapsedTicks = level.getGameTime() - lastTick;
        long minTicks = TimeHelper.secondsToTicks(ModConfig.get().world.catchUp.copper.minSeconds);
        if (elapsedTicks < minTicks) {
            return;
        }
        long maxTicks = TimeHelper.daysToTicks(ModConfig.get().world.catchUp.copper.maxDays);
        applyCatchUp(level, chunk, Math.min(elapsedTicks, maxTicks));
    }

    public static void onPlayerSleep(ServerLevel level, LevelChunk chunk, long sleepTime) {
        if (!ModConfig.get().world.catchUp.copper.enabled) {
            return;
        }
        applyCatchUp(level, chunk, sleepTime);
    }

    private static void applyCatchUp(ServerLevel level, LevelChunk chunk, long elapsedTicks) {
        int randomTickSpeed = level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING);
        if (randomTickSpeed <= 0) {
            return;
        }
        long attempts = getAttempts(elapsedTicks, randomTickSpeed, level.random);
        if (attempts <= 0) {
            return;
        }
        simulateOxidation(level, findOxidizableCopper(chunk), attempts, level.random);
    }

    private static void simulateOxidation(ServerLevel level, List<BlockPos> copperBlocks, long attempts, RandomSource random) {
        for (long i = 0; i < attempts; i++) {
            if (copperBlocks.isEmpty()) {
                return;
            }
            copperBlocks.removeIf(pos -> {
                BlockState state = level.getBlockState(pos);
                if (!isOxidizableCopper(state)) {
                    return true;
                }
                state.randomTick(level, pos, random);
                BlockState updatedState = level.getBlockState(pos);
                return !isOxidizableCopper(updatedState);
            });
        }
    }

    private static long getAttempts(long elapsedTicks, int randomTickSpeed, RandomSource random) {
        double expected = (double) elapsedTicks * randomTickSpeed / BLOCKS_PER_SECTION;
        long attempts = (long) expected;
        if (random.nextDouble() < expected - attempts) {
            attempts++;
        }
        return Math.min(attempts, MAX_ATTEMPTS_PER_BLOCK);
    }

    private static List<BlockPos> findOxidizableCopper(LevelChunk chunk) {
        List<BlockPos> copperBlocks = new ArrayList<>();
        LevelChunkSection[] sections = chunk.getSections();
        ChunkPos chunkPos = chunk.getPos();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (!mayContainOxidizableCopper(section)) {
                continue;
            }
            int minY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            for (int y = 0; y < SectionPos.SECTION_SIZE; y++) {
                for (int z = 0; z < SectionPos.SECTION_SIZE; z++) {
                    for (int x = 0; x < SectionPos.SECTION_SIZE; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (isOxidizableCopper(state)) {
                            copperBlocks.add(new BlockPos(minX + x, minY + y, minZ + z));
                        }
                    }
                }
            }
        }
        return copperBlocks;
    }

    private static boolean mayContainOxidizableCopper(LevelChunkSection section) {
        return section != null && !section.hasOnlyAir() && section.isRandomlyTickingBlocks() && section.maybeHas(CopperCatchUpHandler::isOxidizableCopper);
    }

    public static boolean isOxidizableCopper(BlockState state) {
        return state.getBlock() instanceof WeatheringCopper weathering && weathering.getAge() != WeatheringCopper.WeatherState.OXIDIZED;
    }
}
