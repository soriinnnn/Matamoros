package com.moros.anvil.durability;

import com.moros.config.AnvilConfig;
import com.moros.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

public final class AnvilDurabilityManager {
    private AnvilDurabilityManager() {}

    public static boolean isAnvil(BlockState state) {
        return state.is(Blocks.ANVIL) || state.is(Blocks.CHIPPED_ANVIL) || state.is(Blocks.DAMAGED_ANVIL);
    }

    public static int getDurability(ServerLevel level, BlockPos pos, BlockState state) {
        AnvilSavedData data = AnvilSavedData.get(level);
        int durability = data.getDurability(pos);
        if (durability >= 0) {
            return durability;
        }

        AnvilConfig config = ModConfig.get().anvil;
        int initialDurability;
        if (state.is(Blocks.DAMAGED_ANVIL)) {
            initialDurability = config.damagedThreshold;
        } 
        else if (state.is(Blocks.CHIPPED_ANVIL)) {
            initialDurability = config.chippedThreshold;
        } 
        else {
            initialDurability = config.maxDurability;
        }

        data.setDurability(pos, initialDurability);
        return initialDurability;
    }

    public static void setDurability(ServerLevel level, BlockPos pos, int durability) {
        AnvilSavedData.get(level).setDurability(pos, durability);
    }

    public static void remove(ServerLevel level, BlockPos pos) {
        AnvilSavedData.get(level).remove(pos);
    }

    public static int consumeUse(ServerLevel level, BlockPos pos, BlockState state) {
        int current = getDurability(level, pos, state);
        int remaining = current - 1;

        if (remaining <= 0) {
            remove(level, pos);
            level.removeBlock(pos, false);
            level.levelEvent(LevelEvent.SOUND_ANVIL_BROKEN, pos, 0);
            return 0;
        }

        setDurability(level, pos, remaining);
        Direction facing = state.getValue(AnvilBlock.FACING);
        AnvilConfig config = ModConfig.get().anvil;

        if (remaining <= config.damagedThreshold && !state.is(Blocks.DAMAGED_ANVIL)) {
            level.setBlock(pos, Blocks.DAMAGED_ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, facing), Block.UPDATE_ALL);
        } 
        else if (remaining <= config.chippedThreshold && state.is(Blocks.ANVIL)) {
            level.setBlock(pos, Blocks.CHIPPED_ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, facing), Block.UPDATE_ALL);
        }

        level.levelEvent(LevelEvent.SOUND_ANVIL_USED, pos, 0);
        return remaining;
    }

    public static boolean repairWithIronBlock(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.is(Blocks.CHIPPED_ANVIL) && !state.is(Blocks.DAMAGED_ANVIL)) {
            return false;
        }

        int current = getDurability(level, pos, state);
        AnvilConfig config = ModConfig.get().anvil;
        int repaired = Math.min(current + config.ironBlockRepairAmount, config.maxDurability);
        setDurability(level, pos, repaired);

        Direction facing = state.getValue(AnvilBlock.FACING);
        if (repaired > config.chippedThreshold) {
            level.setBlock(pos, Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, facing), Block.UPDATE_ALL);
        } 
        else if (repaired > config.damagedThreshold) {
            level.setBlock(pos, Blocks.CHIPPED_ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, facing), Block.UPDATE_ALL);
        } 
        else {
            level.setBlock(pos, Blocks.DAMAGED_ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, facing), Block.UPDATE_ALL);
        }

        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }
}
