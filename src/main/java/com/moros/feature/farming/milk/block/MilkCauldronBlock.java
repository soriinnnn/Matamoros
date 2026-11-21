package com.moros.feature.farming.milk.block;

import com.mojang.serialization.MapCodec;
import com.moros.feature.farming.milk.effect.MilkEffectHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class MilkCauldronBlock extends LayeredCauldronBlock {
    public static final MapCodec<MilkCauldronBlock> CODEC = simpleCodec(MilkCauldronBlock::new);

    public MilkCauldronBlock(BlockBehaviour.Properties properties) {
        super(null, MilkCauldronInteractions.MILK, properties);
    }

    @SuppressWarnings("unchecked")
    @Override @NotNull
    public MapCodec<LayeredCauldronBlock> codec() {
        return (MapCodec<LayeredCauldronBlock>) (MapCodec<?>) CODEC;
    }

    @Override @NotNull
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(Items.CAULDRON);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide() && entity instanceof LivingEntity living && this.isEntityInsideContent(state, pos, entity)) {
            MilkEffectHandler.cleanseEffects(living);
        }
    }
}
