package com.moros.core.tab;

import com.moros.Matamoros;
import com.moros.core.block.ModBlocks;
import com.moros.core.item.ModItems;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

public final class VanillaCreativeTabs {
    private VanillaCreativeTabs() {}

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.addAfter(Items.IRON_NUGGET, ModItems.COPPER_NUGGET);
            entries.addAfter(Items.BONE_MEAL, ModItems.MANURE);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.addAfter(Items.DIAMOND_HORSE_ARMOR, ModItems.WOLF_ARMOR);
            entries.addAfter(Items.TIPPED_ARROW, ModItems.MILK_ARROW);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> {
            entries.addAfter(Items.MILK_BUCKET, ModItems.MILK_BOWL);
            entries.addAfter(ModItems.MILK_BOWL, ModItems.MILK_BOTTLE);
            entries.addAfter(ModItems.MILK_BOTTLE, ModItems.SPLASH_MILK_BOTTLE);
            entries.addAfter(ModItems.SPLASH_MILK_BOTTLE, ModItems.LINGERING_MILK_BOTTLE);
            entries.addAfter(Items.SWEET_BERRIES, ModItems.BLUE_BERRY);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> {
            entries.addAfter(Items.SWEET_BERRIES, ModItems.BLUE_BERRY);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
            entries.addAfter(Items.CRAFTING_TABLE, ModBlocks.FLINT_CRAFTING_TABLE);
            entries.addAfter(ModBlocks.FLINT_CRAFTING_TABLE, ModBlocks.COPPER_CRAFTING_TABLE);
            entries.addAfter(ModBlocks.COPPER_CRAFTING_TABLE, ModBlocks.SILVER_CRAFTING_TABLE);
            entries.addAfter(ModBlocks.SILVER_CRAFTING_TABLE, ModBlocks.MITHRIL_CRAFTING_TABLE);
            entries.addAfter(ModBlocks.MITHRIL_CRAFTING_TABLE, ModBlocks.ADAMANTIUM_CRAFTING_TABLE);
            entries.addAfter(Items.FURNACE, ModBlocks.BRICK_FURNACE);
            entries.addAfter(ModBlocks.BRICK_FURNACE, ModBlocks.DEEPSLATE_FURNACE);
            entries.addAfter(ModBlocks.DEEPSLATE_FURNACE, ModBlocks.NETHERRACK_FURNACE);
            entries.addAfter(Items.ENCHANTING_TABLE, ModBlocks.EMERALD_ENCHANTING_TABLE);
        });
        Matamoros.LOGGER.info("Registered vanilla creative tab entries");
    }
}
