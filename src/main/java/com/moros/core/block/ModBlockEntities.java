package com.moros.core.block;

import com.moros.Matamoros;
import com.moros.furnace.block.entity.TieredFurnaceBlockEntity;
import com.moros.furnace.tier.FurnaceTier;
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

    public static void initialize() {
        Matamoros.LOGGER.info("Registered block entities");
    }
}
