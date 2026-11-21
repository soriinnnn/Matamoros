package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.foundation.registry.ModBlocks;
import com.moros.foundation.registry.ModItems;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    private ModCreativeTabs() {}

    public static final ResourceKey<CreativeModeTab> MATAMOROS_TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Matamoros.id("matamoros_tab"));

    public static final CreativeModeTab MATAMOROS_TAB = FabricItemGroup.builder()
            .icon(() -> new ItemStack(ModItems.MITHRIL_INGOT))
            .title(Component.translatable("itemGroup.matamoros"))
            .displayItems((itemDisplayParameters, output) -> {
                output.accept(ModBlocks.SILVER_ORE);
                output.accept(ModBlocks.DEEPSLATE_SILVER_ORE);
                output.accept(ModBlocks.RAW_SILVER_BLOCK);
                output.accept(ModItems.RAW_SILVER);
                output.accept(ModBlocks.SILVER_BLOCK);
                output.accept(ModItems.SILVER_INGOT);
                output.accept(ModItems.SILVER_NUGGET);

                output.accept(ModBlocks.MITHRIL_ORE);
                output.accept(ModBlocks.DEEPSLATE_MITHRIL_ORE);
                output.accept(ModBlocks.RAW_MITHRIL_BLOCK);
                output.accept(ModItems.RAW_MITHRIL);
                output.accept(ModBlocks.MITHRIL_BLOCK);
                output.accept(ModBlocks.MITHRIL_ANVIL);
                output.accept(ModBlocks.CHIPPED_MITHRIL_ANVIL);
                output.accept(ModBlocks.DAMAGED_MITHRIL_ANVIL);
                output.accept(ModItems.MITHRIL_INGOT);
                output.accept(ModItems.MITHRIL_NUGGET);

                output.accept(ModBlocks.ADAMANTIUM_ORE);
                output.accept(ModBlocks.DEEPSLATE_ADAMANTIUM_ORE);
                output.accept(ModBlocks.RAW_ADAMANTIUM_BLOCK);
                output.accept(ModItems.RAW_ADAMANTIUM);
                output.accept(ModBlocks.ADAMANTIUM_BLOCK);
                output.accept(ModBlocks.ADAMANTIUM_ANVIL);
                output.accept(ModItems.ADAMANTIUM_INGOT);
                output.accept(ModItems.ADAMANTIUM_NUGGET);

                output.accept(ModBlocks.ANCIENT_METAL_BLOCK);
                output.accept(ModItems.ANCIENT_METAL_INGOT);
                output.accept(ModItems.ANCIENT_METAL_NUGGET);

                output.accept(ModBlocks.BRICK_FURNACE);
                output.accept(ModBlocks.DEEPSLATE_FURNACE);
                output.accept(ModBlocks.NETHERRACK_FURNACE);

                output.accept(ModItems.FLINT_SHARD);
                output.accept(ModItems.DIAMOND_SHARD);
                output.accept(ModItems.EMERALD_SHARD);
                output.accept(ModItems.LEATHER_CORD);
                output.accept(ModItems.BLACK_SLIME_BALL);
                output.accept(ModItems.MANURE);
                output.accept(ModItems.BLUE_BERRY);
                output.accept(ModItems.ONION);
                output.accept(ModItems.TOMATO);
                output.accept(ModItems.TOMATO_SEEDS);
                output.accept(ModItems.CABBAGE);
                output.accept(ModItems.CABBAGE_LEAF);
                output.accept(ModItems.CABBAGE_SEEDS);
                output.accept(ModItems.RICE);
                output.accept(ModItems.PUMPKIN_SLICE);
                output.accept(ModItems.BARBECUE_STICK);
                output.accept(ModItems.FRIED_EGG);
                output.accept(ModItems.EGG_SANDWICH);
                output.accept(ModItems.CHICKEN_SANDWICH);
                output.accept(ModItems.HAMBURGER);
                output.accept(ModItems.BACON_SANDWICH);
                output.accept(ModItems.MUTTON_WRAP);
                output.accept(ModItems.MILK_BOWL);
                output.accept(ModItems.RICE_BOWL);
                output.accept(ModItems.COOKED_RICE);
                output.accept(ModItems.TROPICAL_FISH_ROLL);
                output.accept(ModItems.KELP_ROLL);
                output.accept(ModItems.KELP_ROLL_SLICE);
                output.accept(ModItems.FRUIT_SALAD);
                output.accept(ModItems.MIXED_SALAD);
                output.accept(ModItems.NETHER_SALAD);
                output.accept(ModItems.CHICKEN_SOUP);
                output.accept(ModItems.VEGETABLE_SOUP);
                output.accept(ModItems.FISH_STEW);
                output.accept(ModItems.FRIED_RICE);
                output.accept(ModItems.PUMPKIN_SOUP);
                output.accept(ModItems.APPLE_PIE);
                output.accept(ModItems.CHOCOLATE_PIE);
                output.accept(ModItems.SWEET_BERRY_CHEESECAKE);
                output.accept(ModItems.BLUE_BERRY_CHEESECAKE);
                output.accept(ModItems.GLOW_BERRY_CHEESECAKE);
                output.accept(ModItems.CHEESE);
                output.accept(ModItems.HONEY_COOKIE);
                output.accept(ModItems.SWEET_BERRY_COOKIE);
                output.accept(ModItems.BLUE_BERRY_COOKIE);
                output.accept(ModItems.GLOW_BERRY_COOKIE);
                output.accept(ModItems.MELON_POPSICLE);
                output.accept(ModItems.MILK_BOTTLE);
                output.accept(ModItems.SPLASH_MILK_BOTTLE);
                output.accept(ModItems.LINGERING_MILK_BOTTLE);
                output.accept(ModItems.MILK_ARROW);

                output.accept(ModItems.FLINT_KNIFE);
                output.accept(ModItems.FLINT_HATCHET);
                output.accept(ModItems.FLINT_SHOVEL);
                output.accept(ModItems.FLINT_AXE);

                output.accept(ModItems.COPPER_SWORD);
                output.accept(ModItems.COPPER_SHOVEL);
                output.accept(ModItems.COPPER_PICKAXE);
                output.accept(ModItems.COPPER_AXE);
                output.accept(ModItems.COPPER_HOE);
                output.accept(ModItems.COPPER_HAMMER);
                output.accept(ModItems.COPPER_DAGGER);
                output.accept(ModItems.COPPER_HELMET);
                output.accept(ModItems.COPPER_CHESTPLATE);
                output.accept(ModItems.COPPER_LEGGINGS);
                output.accept(ModItems.COPPER_BOOTS);
                output.accept(ModItems.COPPER_HORSE_ARMOR);

                output.accept(ModItems.SILVER_SWORD);
                output.accept(ModItems.SILVER_SHOVEL);
                output.accept(ModItems.SILVER_PICKAXE);
                output.accept(ModItems.SILVER_AXE);
                output.accept(ModItems.SILVER_HOE);
                output.accept(ModItems.SILVER_HAMMER);
                output.accept(ModItems.SILVER_DAGGER);

                output.accept(ModItems.IRON_HAMMER);
                output.accept(ModItems.IRON_DAGGER);
                output.accept(ModItems.GOLD_HAMMER);
                output.accept(ModItems.GOLD_DAGGER);

                output.accept(ModItems.ANCIENT_METAL_CHAINMAIL_HELMET);
                output.accept(ModItems.ANCIENT_METAL_CHAINMAIL_CHESTPLATE);
                output.accept(ModItems.ANCIENT_METAL_CHAINMAIL_LEGGINGS);
                output.accept(ModItems.ANCIENT_METAL_CHAINMAIL_BOOTS);

                output.accept(ModItems.MITHRIL_SWORD);
                output.accept(ModItems.MITHRIL_SHOVEL);
                output.accept(ModItems.MITHRIL_PICKAXE);
                output.accept(ModItems.MITHRIL_AXE);
                output.accept(ModItems.MITHRIL_HOE);
                output.accept(ModItems.MITHRIL_HAMMER);
                output.accept(ModItems.MITHRIL_DAGGER);
                output.accept(ModItems.MITHRIL_HELMET);
                output.accept(ModItems.MITHRIL_CHESTPLATE);
                output.accept(ModItems.MITHRIL_LEGGINGS);
                output.accept(ModItems.MITHRIL_BOOTS);
                output.accept(ModItems.MITHRIL_HORSE_ARMOR);

                output.accept(ModItems.ADAMANTIUM_SWORD);
                output.accept(ModItems.ADAMANTIUM_SHOVEL);
                output.accept(ModItems.ADAMANTIUM_PICKAXE);
                output.accept(ModItems.ADAMANTIUM_AXE);
                output.accept(ModItems.ADAMANTIUM_HOE);
                output.accept(ModItems.ADAMANTIUM_HAMMER);
                output.accept(ModItems.ADAMANTIUM_DAGGER);

                output.accept(ModItems.NETHERITE_HORSE_ARMOR);
                output.accept(ModItems.WOLF_ARMOR);
                output.accept(ModItems.GHOUL_SPAWN_EGG);
                output.accept(ModItems.SHADOW_SPAWN_EGG);
                output.accept(ModItems.WIGHT_SPAWN_EGG);
                output.accept(ModItems.REVENANT_SPAWN_EGG);
                output.accept(ModItems.INVISIBLE_STALKER_SPAWN_EGG);
                output.accept(ModItems.LONGDEAD_SPAWN_EGG);
                output.accept(ModItems.BONE_LORD_SPAWN_EGG);
                output.accept(ModItems.WOOD_SPIDER_SPAWN_EGG);
                output.accept(ModItems.BLACK_SLIME_SPAWN_EGG);
                output.accept(ModItems.STONE_ELEMENTAL_SPAWN_EGG);
                output.accept(ModItems.OBSIDIAN_ELEMENTAL_SPAWN_EGG);
                output.accept(ModItems.NETHERRACK_ELEMENTAL_SPAWN_EGG);
                output.accept(ModItems.END_ROCK_ELEMENTAL_SPAWN_EGG);
            })
            .build();

    public static void initialize() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, MATAMOROS_TAB_KEY, MATAMOROS_TAB);
        Matamoros.LOGGER.info("Registered creative tabs");
    }
}
