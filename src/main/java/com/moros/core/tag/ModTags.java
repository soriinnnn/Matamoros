package com.moros.core.tag;

import com.moros.Matamoros;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    private ModTags() {}

    public static final class Blocks {
        private Blocks() {}

        public static final TagKey<Block> GRAZING_TURF = tag("grazing_turf");
        public static final TagKey<Block> GRAZING_FOLIAGE = tag("grazing_foliage");
        public static final TagKey<Block> EDIBLE_MUSHROOMS = tag("edible_mushrooms");
        public static final TagKey<Block> COW_FOOD = tag("cow_food");
        public static final TagKey<Block> MOOSHROOM_FOOD = tag("mooshroom_food");
        public static final TagKey<Block> GOAT_FOOD = tag("goat_food");

        private static TagKey<Block> tag(String path) {
            return TagKey.create(Registries.BLOCK, Matamoros.id(path));
        }
    }

    public static final class Items {
        private Items() {}

        public static final TagKey<Item> COPPER = tag("copper");
        public static final TagKey<Item> SILVER = tag("silver");
        public static final TagKey<Item> IRON = tag("iron");
        public static final TagKey<Item> GOLD = tag("gold");
        public static final TagKey<Item> DIAMOND = tag("diamond");
        public static final TagKey<Item> EMERALD = tag("emerald");
        public static final TagKey<Item> FLINT = tag("flint");
        public static final TagKey<Item> MITHRIL = tag("mithril");
        public static final TagKey<Item> ADAMANTIUM = tag("adamantium");
        public static final TagKey<Item> ANCIENT_METAL = tag("ancient_metal");
        public static final TagKey<Item> NETHERITE = tag("netherite");
        public static final TagKey<Item> QUALIFIABLE = tag("qualifiable");

        private static TagKey<Item> tag(String path) {
            return TagKey.create(Registries.ITEM, Matamoros.id(path));
        }
    }

    public static final class EntityTypes {
        private EntityTypes() {}

        public static final TagKey<EntityType<?>> TAMABLE = tag("tamable");
        public static final TagKey<EntityType<?>> PRODUCES_MANURE = tag("produces_manure");
        public static final TagKey<EntityType<?>> REQUIRES_WELFARE = tag("requires_welfare");
        public static final TagKey<EntityType<?>> PREDATORS = tag("predators");

        private static TagKey<EntityType<?>> tag(String path) {
            return TagKey.create(Registries.ENTITY_TYPE, Matamoros.id(path));
        }
    }
}
