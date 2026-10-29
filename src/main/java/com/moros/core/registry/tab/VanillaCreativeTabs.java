package com.moros.core.registry.tab;

import com.moros.Matamoros;
import com.moros.core.registry.item.ModItems;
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
        });
        Matamoros.LOGGER.info("Registered vanilla creative tab entries");
    }
}
