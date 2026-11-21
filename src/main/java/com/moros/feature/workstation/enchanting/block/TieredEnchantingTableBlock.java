package com.moros.feature.workstation.enchanting.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.moros.foundation.registry.ModBlockEntities;
import com.moros.feature.workstation.enchanting.block.entity.TieredEnchantingTableBlockEntity;
import com.moros.feature.workstation.enchanting.menu.TieredEnchantmentMenu;
import com.moros.feature.workstation.enchanting.tier.EnchantingTier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TieredEnchantingTableBlock extends EnchantingTableBlock {
    public static final MapCodec<TieredEnchantingTableBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(propertiesCodec(), EnchantingTier.CODEC.fieldOf("tier").forGetter(TieredEnchantingTableBlock::getTier)).apply(instance, TieredEnchantingTableBlock::new)
    );

    private final EnchantingTier tier;

    public TieredEnchantingTableBlock(BlockBehaviour.Properties properties, EnchantingTier tier) {
        super(properties);
        this.tier = tier;
    }

    public EnchantingTier getTier() {
        return tier;
    }

    @SuppressWarnings("unchecked") @Override @NotNull
    public MapCodec<EnchantingTableBlock> codec() {
        return (MapCodec<EnchantingTableBlock>) (MapCodec<?>) CODEC;
    }

    @Override @NotNull
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TieredEnchantingTableBlockEntity(pos, state);
    }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide ? createTickerHelper(blockEntityType, ModBlockEntities.TIERED_ENCHANTING_TABLE, TieredEnchantingTableBlockEntity::bookAnimationTick) : null;
    }

    @Nullable @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof Nameable nameable)) {
            return null;
        }
        Component title = nameable.getDisplayName();
        return new SimpleMenuProvider((syncId, inventory, player) -> new TieredEnchantmentMenu(syncId, inventory, ContainerLevelAccess.create(level, pos), this.tier), title);
    }
}
