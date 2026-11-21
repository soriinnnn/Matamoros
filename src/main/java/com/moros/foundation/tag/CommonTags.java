package com.moros.foundation.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class CommonTags {
    private CommonTags() {}

    public static final class Blocks {
        private Blocks() {}

        public static final TagKey<Block> ORES = tag("ores");
        public static final TagKey<Block> STONE_ORES_IN_GROUND = tag("ores_in_ground/stone");
        public static final TagKey<Block> DEEPSLATE_ORES_IN_GROUND = tag("ores_in_ground/deepslate");
        public static final TagKey<Block> STORAGE_BLOCKS = tag("storage_blocks");

        private static TagKey<Block> tag(String path) {
            return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", path));
        }
    }

    public static final class Items {
        private Items() {}

        public static final TagKey<Item> ORES = tag("ores");
        public static final TagKey<Item> STONE_ORES_IN_GROUND = tag("ores_in_ground/stone");
        public static final TagKey<Item> DEEPSLATE_ORES_IN_GROUND = tag("ores_in_ground/deepslate");
        public static final TagKey<Item> INGOTS = tag("ingots");
        public static final TagKey<Item> NUGGETS = tag("nuggets");
        public static final TagKey<Item> RAW_MATERIALS = tag("raw_materials");
        public static final TagKey<Item> STORAGE_BLOCKS = tag("storage_blocks");
        public static final TagKey<Item> ARMORS = tag("armors");
        public static final TagKey<Item> SWORDS = tag("swords");
        public static final TagKey<Item> AXES = tag("axes");
        public static final TagKey<Item> PICKAXES = tag("pickaxes");
        public static final TagKey<Item> SHOVELS = tag("shovels");
        public static final TagKey<Item> HOES = tag("hoes");
        public static final TagKey<Item> DAGGERS = tag("daggers");
        public static final TagKey<Item> HAMMERS = tag("hammers");
        public static final TagKey<Item> FOODS = tag("foods");
        public static final TagKey<Item> FOODS_BERRIES = tag("foods/berries");
        public static final TagKey<Item> FOODS_FRUITS = tag("foods/fruits");
        public static final TagKey<Item> FOODS_VEGETABLES = tag("foods/vegetables");
        public static final TagKey<Item> FOODS_SOUPS = tag("foods/soups");

        private static TagKey<Item> tag(String path) {
            return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
        }
    }
}
