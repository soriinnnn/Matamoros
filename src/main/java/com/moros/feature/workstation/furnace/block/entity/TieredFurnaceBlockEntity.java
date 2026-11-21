package com.moros.feature.workstation.furnace.block.entity;

import com.moros.foundation.registry.ModBlockEntities;
import com.moros.feature.workstation.furnace.tier.FurnaceTier;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class TieredFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
    private final FurnaceTier tier;

    public TieredFurnaceBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, FurnaceTier.of(state.getBlock()));
    }

    public TieredFurnaceBlockEntity(BlockPos pos, BlockState state, FurnaceTier tier) {
        super(ModBlockEntities.TIERED_FURNACE, pos, state, RecipeType.SMELTING);
        this.tier = tier;
    }

    public FurnaceTier getTier() {
        return tier;
    }

    @Override @NotNull
    protected Component getDefaultName() {
        return Component.translatable("container.matamoros." + tier.name().toLowerCase(Locale.ROOT) + "_furnace");
    }

    @Override @NotNull
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new FurnaceMenu(id, inventory, this, this.dataAccess);
    }
}
