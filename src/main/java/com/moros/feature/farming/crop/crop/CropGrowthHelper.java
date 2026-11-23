package com.moros.feature.farming.crop.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class CropGrowthHelper {
    private CropGrowthHelper() {}

    public static boolean isGrowthComplete(BlockPos pos, BlockState state, ServerLevel level) {
        Block block = state.getBlock();
        return switch (block) {
            case CropBlock crop -> crop.isMaxAge(state);
            case StemBlock stem -> hasStemFruit(pos, state, level);
            case SugarCaneBlock cane -> isColumnCapped(pos, state, level);
            case CactusBlock cactus -> isColumnCapped(pos, state, level);
            case BambooStalkBlock bamboo -> isBambooComplete(pos, state, level);
            case SweetBerryBushBlock bush -> state.getValue(SweetBerryBushBlock.AGE) >= SweetBerryBushBlock.MAX_AGE;
            case CocoaBlock cocoa -> state.getValue(CocoaBlock.AGE) >= CocoaBlock.MAX_AGE;
            case NetherWartBlock wart -> state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE;
            case PitcherCropBlock pitcher -> state.getValue(PitcherCropBlock.AGE) >= PitcherCropBlock.MAX_AGE;
            default -> false;
        };
    }
    
    private static boolean hasStemFruit(BlockPos pos, BlockState state, ServerLevel level) {
        if (state.getValue(StemBlock.AGE) < StemBlock.MAX_AGE) {
            return false;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Block adjacent = level.getBlockState(pos.relative(direction)).getBlock();
            if (adjacent == Blocks.PUMPKIN || adjacent == Blocks.MELON) {
                return true;
            }
        }
        return false;
    }

    private static boolean isColumnCapped(BlockPos pos, BlockState state, ServerLevel level) {
        Block block = state.getBlock();
        if (!level.getBlockState(pos.above()).isAir()) {
            return true;
        }
        int height = 1;
        while (level.getBlockState(pos.below(height)).is(block)) {
            height++;
        }
        return height >= 3;
    }

    private static boolean isBambooComplete(BlockPos pos, BlockState state, ServerLevel level) {
        if (state.getValue(BambooStalkBlock.STAGE) == BambooStalkBlock.STAGE_DONE_GROWING || !level.isEmptyBlock(pos.above())) {
            return true;
        }
        int height = 1;
        while (level.getBlockState(pos.below(height)).is(Blocks.BAMBOO)) {
            height++;
        }
        return height >= BambooStalkBlock.MAX_HEIGHT;
    }
}
