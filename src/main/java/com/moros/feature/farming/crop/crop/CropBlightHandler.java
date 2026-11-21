package com.moros.feature.farming.crop.crop;

import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.moon.MoonPhaseType;
import com.moros.feature.world.moon.MoonSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

public final class CropBlightHandler {
    private CropBlightHandler() {}

    public static boolean isBlighted(BlockState state) {
        return state.hasProperty(CropStateProperties.BLIGHTED) && state.getValue(CropStateProperties.BLIGHTED);
    }

    public static void cureCrop(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(CropStateProperties.BLIGHTED, false), Block.UPDATE_ALL);
        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 0);
    }

    public static void blightCrop(Level level, BlockPos pos, BlockState state) {
        if (state.hasProperty(CropStateProperties.BLIGHTED) && !state.getValue(CropStateProperties.BLIGHTED)) {
            level.setBlock(pos, state.setValue(CropStateProperties.BLIGHTED, true), Block.UPDATE_ALL);
        }
    }

    public static boolean handleBlightTick(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (!isBlighted(state)) {
            return tryBlightCrop(level, pos, state, random);
        }
        int witherChance = ModConfig.get().agriculture.blightWitherChance;
        if (witherChance > 0 && random.nextInt(witherChance) == 0) {
            level.destroyBlock(pos, false);
        }
        return true;
    }

    public static boolean handleBoneMeal(ItemStack stack, Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.is(Blocks.GRASS_BLOCK)) {
            return false;
        }
        if (random.nextFloat() < ModConfig.get().agriculture.boneMealFailureChance) {
            if (!level.isClientSide()) {
                stack.shrink(1);
                level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 0);
            }
            return true;
        }
        return false;
    }
    
    private static boolean tryBlightCrop(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }
        if (MoonSavedData.get(level).getCurrentPhase() != MoonPhaseType.BLOOD_MOON || !TimeHelper.isNight(level.getDayTime())) {
            return false;
        }
        int blightChance = ModConfig.get().agriculture.bloodMoonBlightChance;
        if (blightChance > 0 && random.nextInt(blightChance) == 0) {
            blightCrop(level, pos, state);
            return true;
        }
        return false;
    }
}
