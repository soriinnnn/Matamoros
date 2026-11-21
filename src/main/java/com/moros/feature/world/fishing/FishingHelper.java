package com.moros.feature.world.fishing;

import com.moros.feature.world.TimeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class FishingHelper {
    public static final int MIN_WAIT_TICKS = 1000;
    public static final int MAX_WAIT_TICKS = 6000;
    public static final int OPEN_WATER_RADIUS = 8;
    public static final int OPEN_WATER_DEPTH = 8;
    
    private static final float NO_SKY_PENALTY_CHANCE = 0.5F;
    private static final float OPEN_WATER_CHANCE = 0.5F;
    private static final float RAINING_CHANCE = 0.5F;
    private static final float OCEAN_CHANCE = 0.5F;
    private static final float TWILIGHT_CHANCE = 0.25F;
    
    private static final int THUNDER_BONUS = 2;
    private static final int TWILIGHT_BONUS = 4;

    private FishingHelper() {}

    public static int getInitialWaitTicks(RandomSource random, int lureSpeed) {
        int ticks = Mth.nextInt(random, MIN_WAIT_TICKS, MAX_WAIT_TICKS);
        return Math.max(0, ticks - lureSpeed);
    }

    public static boolean isWideOpenWater(Level level, BlockPos centerPos) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int px = centerPos.getX();
        int py = centerPos.getY();
        int pz = centerPos.getZ();
        for (int dx = -OPEN_WATER_RADIUS; dx <= OPEN_WATER_RADIUS; dx++) {
            for (int dz = -OPEN_WATER_RADIUS; dz <= OPEN_WATER_RADIUS; dz++) {
                for (int dy = 0; dy < OPEN_WATER_DEPTH; dy++) {
                    pos.set(px + dx, py - dy, pz + dz);
                    BlockState state = level.getBlockState(pos);
                    if (!state.is(Blocks.WATER) && !state.getFluidState().is(FluidTags.WATER)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static int calculateFishingSpeed(ServerLevel level, BlockPos pos, boolean isWideOpenWater, RandomSource random) {
        int i = 1;
        if (isWideOpenWater && random.nextFloat() < OPEN_WATER_CHANCE) {
            i++;
        }
        BlockPos abovePos = pos.above();
        if (level.isRainingAt(abovePos) && random.nextFloat() < RAINING_CHANCE) {
            i++;
            if (level.isThundering()) {
                i += THUNDER_BONUS;
            }
        }
        if (!level.canSeeSky(abovePos) && random.nextFloat() < NO_SKY_PENALTY_CHANCE) {
            i--;
        }
        long dayTime = level.getDayTime();
        if ((TimeHelper.isDusk(dayTime) || TimeHelper.isDawn(dayTime)) && random.nextFloat() < TWILIGHT_CHANCE) {
            i += TWILIGHT_BONUS;
        }
        if (level.getBiome(pos).is(BiomeTags.IS_OCEAN) && random.nextFloat() < OCEAN_CHANCE) {
            i++;
        }
        return Math.max(0, i);
    }
}
