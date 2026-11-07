package com.moros.agriculture.crop;

import com.moros.agriculture.soil.FertilizedSoilHandler;
import com.moros.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

public final class CropGrowthHandler {
    private CropGrowthHandler() {}

    public static boolean shouldCropGrow(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canGrowUnderSky(level, pos, random)) {
            return false;
        }
        boolean isFertilized = FertilizedSoilHandler.isFertilized(level, pos.below());
        float baseSlowdown = ModConfig.get().agriculture.cropGrowthSlowdownFactor;
        float speedMultiplier = isFertilized ? ModConfig.get().agriculture.fertilizedSpeedMultiplier : 1.0F;
        int chance = Math.max(1, Math.round(baseSlowdown / Math.max(0.1F, speedMultiplier)));
        return random.nextInt(chance) == 0;
    }

    public static boolean shouldStemGrow(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canGrowUnderSky(level, pos, random)) {
            return false;
        }
        boolean isFertilized = FertilizedSoilHandler.isFertilized(level, pos.below());
        float baseSlowdown = ModConfig.get().agriculture.stemGrowthSlowdownFactor;
        float speedMult = isFertilized ? ModConfig.get().agriculture.fertilizedSpeedMultiplier : 1.0F;
        int chance = Math.max(1, Math.round(baseSlowdown / Math.max(0.1F, speedMult)));
        return random.nextInt(chance) == 0;
    }

    public static boolean shouldSaplingGrow(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canGrowUnderSky(level, pos, random)) {
            return false;
        }
        int chance = Math.max(1, Math.round(ModConfig.get().agriculture.saplingGrowthSlowdownFactor));
        return random.nextInt(chance) == 0;
    }

    public static boolean shouldSugarCaneGrow(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canGrowUnderSky(level, pos, random)) {
            return false;
        }
        int chance = Math.max(1, Math.round(ModConfig.get().agriculture.sugarCaneGrowthSlowdownFactor));
        return random.nextInt(chance) == 0;
    }

    public static boolean shouldBerryBushGrow(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canGrowUnderSky(level, pos, random)) {
            return false;
        }
        int chance = Math.max(1, Math.round(ModConfig.get().agriculture.berryBushGrowthSlowdownFactor));
        return random.nextInt(chance) == 0;
    }

    public static boolean shouldUnderwaterCropGrow(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canGrowUnderWater(level, pos, random)) {
            return false;
        }
        boolean isFertilized = FertilizedSoilHandler.isFertilized(level, pos.below());
        float baseSlowdown = ModConfig.get().agriculture.cropGrowthSlowdownFactor;
        float speedMultiplier = isFertilized ? ModConfig.get().agriculture.fertilizedSpeedMultiplier : 1.0F;
        int chance = Math.max(1, Math.round(baseSlowdown / Math.max(0.1F, speedMultiplier)));
        return random.nextInt(chance) == 0;
    }

    public static boolean canGrowUnderWater(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!ModConfig.get().agriculture.requireDirectSkyLight) {
            return true;
        }
        if (level.canSeeSky(pos.above())) {
            return true;
        }
        int breakChance = ModConfig.get().agriculture.skyLightFailureBreakChance;
        if (breakChance > 0 && random.nextInt(breakChance) == 0) {
            level.destroyBlock(pos, true);
        }
        return false;
    }

    public static boolean canGrowUnderSky(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!ModConfig.get().agriculture.requireDirectSkyLight) {
            return true;
        }
        if (level.canSeeSky(pos)) {
            return true;
        }
        int breakChance = ModConfig.get().agriculture.skyLightFailureBreakChance;
        if (breakChance > 0 && random.nextInt(breakChance) == 0) {
            level.destroyBlock(pos, true);
        }
        return false;
    }
}
