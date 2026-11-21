package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.foundation.registry.ModBlocks;
import com.moros.foundation.registry.ModItems;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

public final class VanillaCreativeTabs {
    private VanillaCreativeTabs() {}

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.addAfter(Items.IRON_NUGGET, ModItems.COPPER_NUGGET);
            entries.addAfter(Items.SLIME_BALL, ModItems.BLACK_SLIME_BALL);
            entries.addAfter(Items.BONE_MEAL, ModItems.MANURE);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.addAfter(Items.DIAMOND_HORSE_ARMOR, ModItems.WOLF_ARMOR);
            entries.addAfter(Items.TIPPED_ARROW, ModItems.MILK_ARROW);
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> {
            entries.addAfter(Items.MILK_BUCKET, ModItems.MILK_BOWL);
            entries.addAfter(ModItems.MILK_BOWL, ModItems.RICE_BOWL);
            entries.addAfter(ModItems.RICE_BOWL, ModItems.COOKED_RICE);
            entries.addAfter(ModItems.COOKED_RICE, ModItems.TROPICAL_FISH_ROLL);
            entries.addAfter(ModItems.TROPICAL_FISH_ROLL, ModItems.KELP_ROLL);
            entries.addAfter(ModItems.KELP_ROLL, ModItems.KELP_ROLL_SLICE);
            entries.addAfter(ModItems.KELP_ROLL_SLICE, ModItems.FRUIT_SALAD);
            entries.addAfter(ModItems.FRUIT_SALAD, ModItems.MIXED_SALAD);
            entries.addAfter(ModItems.MIXED_SALAD, ModItems.NETHER_SALAD);
            entries.addAfter(ModItems.NETHER_SALAD, ModItems.CHICKEN_SOUP);
            entries.addAfter(ModItems.CHICKEN_SOUP, ModItems.VEGETABLE_SOUP);
            entries.addAfter(ModItems.VEGETABLE_SOUP, ModItems.FISH_STEW);
            entries.addAfter(ModItems.FISH_STEW, ModItems.FRIED_RICE);
            entries.addAfter(ModItems.FRIED_RICE, ModItems.PUMPKIN_SOUP);
            entries.addAfter(ModItems.PUMPKIN_SOUP, ModItems.MILK_BOTTLE);
            entries.addAfter(ModItems.MILK_BOTTLE, ModItems.SPLASH_MILK_BOTTLE);
            entries.addAfter(ModItems.SPLASH_MILK_BOTTLE, ModItems.LINGERING_MILK_BOTTLE);
            entries.addAfter(Items.PUMPKIN_PIE, ModItems.APPLE_PIE);
            entries.addAfter(ModItems.APPLE_PIE, ModItems.CHOCOLATE_PIE);
            entries.addAfter(ModItems.CHOCOLATE_PIE, ModItems.SWEET_BERRY_CHEESECAKE);
            entries.addAfter(ModItems.SWEET_BERRY_CHEESECAKE, ModItems.BLUE_BERRY_CHEESECAKE);
            entries.addAfter(ModItems.BLUE_BERRY_CHEESECAKE, ModItems.GLOW_BERRY_CHEESECAKE);
            entries.addAfter(Items.BREAD, ModItems.CHEESE);
            entries.addAfter(Items.COOKIE, ModItems.HONEY_COOKIE);
            entries.addAfter(ModItems.HONEY_COOKIE, ModItems.SWEET_BERRY_COOKIE);
            entries.addAfter(ModItems.SWEET_BERRY_COOKIE, ModItems.BLUE_BERRY_COOKIE);
            entries.addAfter(ModItems.BLUE_BERRY_COOKIE, ModItems.GLOW_BERRY_COOKIE);
            entries.addAfter(ModItems.GLOW_BERRY_COOKIE, ModItems.MELON_POPSICLE);
            entries.addAfter(Items.SWEET_BERRIES, ModItems.BLUE_BERRY);
            entries.addAfter(Items.MELON_SLICE, ModItems.PUMPKIN_SLICE);
            entries.addAfter(ModItems.PUMPKIN_SLICE, ModItems.BARBECUE_STICK);
            entries.addAfter(ModItems.BARBECUE_STICK, ModItems.FRIED_EGG);
            entries.addAfter(ModItems.FRIED_EGG, ModItems.EGG_SANDWICH);
            entries.addAfter(ModItems.EGG_SANDWICH, ModItems.CHICKEN_SANDWICH);
            entries.addAfter(ModItems.CHICKEN_SANDWICH, ModItems.HAMBURGER);
            entries.addAfter(ModItems.HAMBURGER, ModItems.BACON_SANDWICH);
            entries.addAfter(ModItems.BACON_SANDWICH, ModItems.MUTTON_WRAP);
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
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
            entries.addAfter(Items.ZOMBIE_SPAWN_EGG, ModItems.GHOUL_SPAWN_EGG);
            entries.addAfter(ModItems.GHOUL_SPAWN_EGG, ModItems.SHADOW_SPAWN_EGG);
            entries.addAfter(ModItems.SHADOW_SPAWN_EGG, ModItems.WIGHT_SPAWN_EGG);
            entries.addAfter(ModItems.WIGHT_SPAWN_EGG, ModItems.REVENANT_SPAWN_EGG);
            entries.addAfter(ModItems.REVENANT_SPAWN_EGG, ModItems.INVISIBLE_STALKER_SPAWN_EGG);
            entries.addAfter(ModItems.INVISIBLE_STALKER_SPAWN_EGG, ModItems.LONGDEAD_SPAWN_EGG);
            entries.addAfter(ModItems.LONGDEAD_SPAWN_EGG, ModItems.BONE_LORD_SPAWN_EGG);
            entries.addAfter(ModItems.BONE_LORD_SPAWN_EGG, ModItems.WOOD_SPIDER_SPAWN_EGG);
            entries.addAfter(ModItems.WOOD_SPIDER_SPAWN_EGG, ModItems.BLACK_SLIME_SPAWN_EGG);
            entries.addAfter(ModItems.BLACK_SLIME_SPAWN_EGG, ModItems.STONE_ELEMENTAL_SPAWN_EGG);
            entries.addAfter(ModItems.STONE_ELEMENTAL_SPAWN_EGG, ModItems.OBSIDIAN_ELEMENTAL_SPAWN_EGG);
            entries.addAfter(ModItems.OBSIDIAN_ELEMENTAL_SPAWN_EGG, ModItems.NETHERRACK_ELEMENTAL_SPAWN_EGG);
            entries.addAfter(ModItems.NETHERRACK_ELEMENTAL_SPAWN_EGG, ModItems.END_ROCK_ELEMENTAL_SPAWN_EGG);
        });
        Matamoros.LOGGER.info("Registered vanilla creative tab entries");
    }
}
