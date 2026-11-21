package com.moros.feature.farming.crop.soil;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public final class FertilizedSoilHandler {
    private FertilizedSoilHandler() {}

    public static InteractionResult tryFertilize(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos targetPos = findFarmlandPos(level, context.getClickedPos());
        if (targetPos == null) {
            return InteractionResult.PASS;
        }

        BlockState state = level.getBlockState(targetPos);
        if (!state.hasProperty(SoilStateProperties.FERTILIZED) || state.getValue(SoilStateProperties.FERTILIZED)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        level.setBlock(targetPos, state.setValue(SoilStateProperties.FERTILIZED, true), Block.UPDATE_ALL);
        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, targetPos, 0);

        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.CONSUME;
        }
        
        player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
        if (!player.isCreative()) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    public static boolean isFertilized(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.hasProperty(SoilStateProperties.FERTILIZED) && state.getValue(SoilStateProperties.FERTILIZED);
    }

    private static BlockPos findFarmlandPos(Level level, BlockPos clickedPos) {
        BlockState state = level.getBlockState(clickedPos);
        if (state.getBlock() instanceof FarmBlock) {
            return clickedPos;
        }
        BlockPos belowPos = clickedPos.below();
        if (level.getBlockState(belowPos).getBlock() instanceof FarmBlock) {
            return belowPos;
        }
        return null;
    }
}
