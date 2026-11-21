package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.feature.workstation.enchanting.block.entity.TieredEnchantingTableBlockEntity;
import com.moros.feature.workstation.furnace.block.entity.TieredFurnaceBlockEntity;
import com.moros.feature.workstation.furnace.tier.FurnaceTier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    private ModBlockEntities() {}

    public static final BlockEntityType<TieredFurnaceBlockEntity> TIERED_FURNACE = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        Matamoros.id("tiered_furnace"),
        BlockEntityType.Builder.of((pos, state) -> new TieredFurnaceBlockEntity(pos, state, FurnaceTier.of(state.getBlock())),
            ModBlocks.BRICK_FURNACE,
            ModBlocks.DEEPSLATE_FURNACE,
            ModBlocks.NETHERRACK_FURNACE
        ).build(null)
    );

    public static final BlockEntityType<TieredEnchantingTableBlockEntity> TIERED_ENCHANTING_TABLE = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        Matamoros.id("tiered_enchanting_table"),
        BlockEntityType.Builder.of(TieredEnchantingTableBlockEntity::new,
            ModBlocks.EMERALD_ENCHANTING_TABLE
        ).build(null)
    );

    public static void initialize() {
        Matamoros.LOGGER.info("Registered block entities");
    }
}
