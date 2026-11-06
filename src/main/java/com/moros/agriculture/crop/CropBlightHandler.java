package com.moros.agriculture.crop;

import com.moros.config.ModConfig;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class CropBlightHandler {
    private CropBlightHandler() {}

    public static void initialize() {
        UseBlockCallback.EVENT.register(CropBlightHandler::tryDebugBlight);
    }

    public static InteractionResult tryDebugBlight(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        BlockPos pos = hitResult.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(CropStateProperties.BLIGHTED) || state.getValue(CropStateProperties.BLIGHTED)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        boolean isTrigger = held.is(Items.POISONOUS_POTATO) || (player.isCreative() && player.isShiftKeyDown());
        if (!isTrigger) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            blight(level, pos, state);
            if (!player.isCreative() && held.is(Items.POISONOUS_POTATO)) {
                held.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    public static boolean isBlighted(BlockState state) {
        return state.hasProperty(CropStateProperties.BLIGHTED) && state.getValue(CropStateProperties.BLIGHTED);
    }

    public static void cure(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(CropStateProperties.BLIGHTED, false), Block.UPDATE_ALL);
        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 0);
    }

    public static void blight(Level level, BlockPos pos, BlockState state) {
        if (state.hasProperty(CropStateProperties.BLIGHTED) && !state.getValue(CropStateProperties.BLIGHTED)) {
            level.setBlock(pos, state.setValue(CropStateProperties.BLIGHTED, true), Block.UPDATE_ALL);
        }
    }

    public static boolean handleBlightTick(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (!isBlighted(state)) {
            return false;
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
}
