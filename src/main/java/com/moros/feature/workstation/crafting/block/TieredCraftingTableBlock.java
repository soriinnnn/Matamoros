package com.moros.feature.workstation.crafting.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.moros.feature.workstation.crafting.tier.CraftingTier;
import com.moros.feature.workstation.crafting.tier.TieredCraftingTable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TieredCraftingTableBlock extends CraftingTableBlock implements TieredCraftingTable {
    public static final MapCodec<TieredCraftingTableBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(propertiesCodec(), CraftingTier.CODEC.fieldOf("tier").forGetter(TieredCraftingTableBlock::getTier)).apply(instance, TieredCraftingTableBlock::new)
    );

    private final CraftingTier tier;

    public TieredCraftingTableBlock(BlockBehaviour.Properties properties, CraftingTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public CraftingTier getTier() {
        return tier;
    }

    @SuppressWarnings("unchecked") @Override @NotNull
    public MapCodec<? extends CraftingTableBlock> codec() {
        return (MapCodec<? extends CraftingTableBlock>) (MapCodec<?>) CODEC;
    }

    @Override @NotNull
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((syncId, inventory, player) -> new CraftingMenu(syncId, inventory, ContainerLevelAccess.create(level, pos)), tier.getDisplayName());
    }
}
