package com.moros.feature.farming.crop.block;

import com.mojang.serialization.MapCodec;
import com.moros.foundation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class BlueBerryBushBlock extends SweetBerryBushBlock {
    public static final MapCodec<BlueBerryBushBlock> CODEC = simpleCodec(BlueBerryBushBlock::new);

    public BlueBerryBushBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @SuppressWarnings("unchecked") @Override @NotNull
    public MapCodec<SweetBerryBushBlock> codec() {
        return (MapCodec<SweetBerryBushBlock>) (MapCodec<?>) CODEC;
    }

    @Override @NotNull
    public ItemStack getCloneItemStack(LevelReader levelReader, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(ModItems.BLUE_BERRY);
    }

    @Override @NotNull
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        int currentAge = blockState.getValue(AGE);
        if (currentAge <= 1) {
            return super.useWithoutItem(blockState, level, blockPos, player, blockHitResult);
        }

        boolean isFullyGrown = currentAge == 3;
        int baseDrops = 1 + level.random.nextInt(2);
        int totalDrops = baseDrops + (isFullyGrown ? 1 : 0);
        
        popResource(level, blockPos, new ItemStack(ModItems.BLUE_BERRY, totalDrops));
        level.playSound(null, blockPos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);

        BlockState resetState = blockState.setValue(AGE, 1);
        level.setBlock(blockPos, resetState, Block.UPDATE_CLIENTS);
        level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, resetState));
        
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
