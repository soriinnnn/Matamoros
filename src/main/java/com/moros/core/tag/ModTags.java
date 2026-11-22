package com.moros.core.tag;

import com.moros.Matamoros;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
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
        public static final TagKey<Block> HARVEST_LEVEL_1 = tag("block_harvest_1");
        public static final TagKey<Block> HARVEST_LEVEL_2 = tag("block_harvest_2");
        public static final TagKey<Block> HARVEST_LEVEL_3 = tag("block_harvest_3");
        public static final TagKey<Block> HARVEST_LEVEL_4 = tag("block_harvest_4");
        public static final TagKey<Block> HARVEST_LEVEL_5 = tag("block_harvest_5");
        public static final TagKey<Block> CHIPPED_ANVILS = tag("chipped_anvils");
        public static final TagKey<Block> DAMAGED_ANVILS = tag("damaged_anvils");
        public static final TagKey<Block> IRON_ANVILS = tag("iron_anvils");
        public static final TagKey<Block> COPPER = tag("copper");
        public static final TagKey<Block> SILVER = tag("silver");
        public static final TagKey<Block> IRON = tag("iron");
        public static final TagKey<Block> GOLD = tag("gold");
        public static final TagKey<Block> MITHRIL = tag("mithril");
        public static final TagKey<Block> ADAMANTIUM = tag("adamantium");
        public static final TagKey<Block> ANCIENT_METAL = tag("ancient_metal");
        public static final TagKey<Block> DIAMOND = tag("diamond");
        public static final TagKey<Block> EMERALD = tag("emerald");
        public static final TagKey<Block> NETHERITE = tag("netherite");
        public static final TagKey<Block> SILVER_ORES = tag("silver_ores");
        public static final TagKey<Block> MITHRIL_ORES = tag("mithril_ores");
        public static final TagKey<Block> ADAMANTIUM_ORES = tag("adamantium_ores");
        public static final TagKey<Block> OBSIDIAN = tag("obsidian");
        public static final TagKey<Block> MITHRIL_ANVILS = tag("mithril_anvils");
        public static final TagKey<Block> ADAMANTIUM_ANVILS = tag("adamantium_anvils");
        public static final TagKey<Block> FURNACES = tag("furnaces");
        public static final TagKey<Block> CRAFTING_TABLES = tag("crafting_tables");
        public static final TagKey<Block> PERENNIAL_CROPS = tag("perennial_crops");
        public static final TagKey<Block> RICE_PLANTABLE_ON = tag("rice_plantable_on");
        public static final TagKey<Block> TORCHES = tag("torches");
        public static final TagKey<Block> ZOMBIE_SEE_THROUGH = tag("zombie_see_through");
        public static final TagKey<Block> MOB_UNBREAKABLE_BLOCKS = tag("mob_unbreakable_blocks");
        public static final TagKey<Block> DISTANT_CATCH_UP_CROPS = tag("distant_catch_up_crops");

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
        public static final TagKey<Item> TOOL_HARVEST_LEVEL_1 = tag("tool_harvest_1");
        public static final TagKey<Item> TOOL_HARVEST_LEVEL_2 = tag("tool_harvest_2");
        public static final TagKey<Item> TOOL_HARVEST_LEVEL_3 = tag("tool_harvest_3");
        public static final TagKey<Item> TOOL_HARVEST_LEVEL_4 = tag("tool_harvest_4");
        public static final TagKey<Item> TOOL_HARVEST_LEVEL_5 = tag("tool_harvest_5");
        public static final TagKey<Item> ANVIL_TIER_1 = tag("anvil_tier_1");
        public static final TagKey<Item> ANVIL_TIER_2 = tag("anvil_tier_2");
        public static final TagKey<Item> FUEL_HEAT_TIER_1 = tag("fuel_heat_tier_1");
        public static final TagKey<Item> FUEL_HEAT_TIER_2 = tag("fuel_heat_tier_2");
        public static final TagKey<Item> FUEL_HEAT_TIER_3 = tag("fuel_heat_tier_3");
        public static final TagKey<Item> FUEL_HEAT_TIER_4 = tag("fuel_heat_tier_4");
        public static final TagKey<Item> ITEM_HEAT_TIER_1 = tag("item_heat_tier_1");
        public static final TagKey<Item> ITEM_HEAT_TIER_2 = tag("item_heat_tier_2");
        public static final TagKey<Item> ITEM_HEAT_TIER_3 = tag("item_heat_tier_3");
        public static final TagKey<Item> ITEM_HEAT_TIER_4 = tag("item_heat_tier_4");
        public static final TagKey<Item> FURNACES = tag("furnaces");
        public static final TagKey<Item> STICKS = tag("sticks");
        public static final TagKey<Item> SILVER_ORES = tag("silver_ores");
        public static final TagKey<Item> MITHRIL_ORES = tag("mithril_ores");
        public static final TagKey<Item> ADAMANTIUM_ORES = tag("adamantium_ores");
        public static final TagKey<Item> OBSIDIAN = tag("obsidian");
        public static final TagKey<Item> CRAFTING_TABLES = tag("crafting_tables");
        public static final TagKey<Item> CRAFT_TIER_1 = tag("craft_tier_1");
        public static final TagKey<Item> CRAFT_TIER_2 = tag("craft_tier_2");
        public static final TagKey<Item> CRAFT_TIER_3 = tag("craft_tier_3");
        public static final TagKey<Item> CRAFT_TIER_4 = tag("craft_tier_4");
        public static final TagKey<Item> CRAFT_TIER_5 = tag("craft_tier_5");
        public static final TagKey<Item> FOODS_HIGH_QUALITY = tag("foods/high_quality");
        public static final TagKey<Item> FOODS_BAD_QUALITY = tag("foods/bad_quality");
        public static final TagKey<Item> FOODS_HIGH_SUGAR = tag("foods/high_sugar");
        public static final TagKey<Item> FOODS_HARMFUL = tag("foods/harmful");
        public static final TagKey<Item> FOODS_NEUTRAL = tag("foods/neutral");
        public static final TagKey<Item> FOODS_SWEETS = tag("foods/sweets");
        public static final TagKey<Item> FOODS_SALADS = tag("foods/salads");
        public static final TagKey<Item> FOODS_MEALS = tag("foods/meals");
        public static final TagKey<Item> FOODS_PHYTONUTRIENTS = tag("foods/phytonutrients");
        public static final TagKey<Item> FOODS_SUGAR = tag("foods/sugar");
        public static final TagKey<Item> CORROSION_IMMUNE = tag("corrosion_immune");
        public static final TagKey<Item> CAN_DESTROY_END_CRYSTALS = tag("can_destroy_end_crystals");
        public static final TagKey<Item> DISENCHANTABLE_MATERIALS = tag("disenchantable_materials");
        public static final TagKey<Item> AUTO_MINING_TOOLS = tag("auto_mining_tools");

        private static TagKey<Item> tag(String path) {
            return TagKey.create(Registries.ITEM, Matamoros.id(path));
        }
    }

    public static final class Enchantments {
        private Enchantments() {}

        public static final TagKey<Enchantment> UNIQUE_ENCHANTMENTS = tag("unique_enchantments");

        private static TagKey<Enchantment> tag(String path) {
            return TagKey.create(Registries.ENCHANTMENT, Matamoros.id(path));
        }
    }

    public static final class EntityTypes {
        private EntityTypes() {}

        public static final TagKey<EntityType<?>> TAMABLE = tag("tamable");
        public static final TagKey<EntityType<?>> PRODUCES_MANURE = tag("produces_manure");
        public static final TagKey<EntityType<?>> REQUIRES_WELFARE = tag("requires_welfare");
        public static final TagKey<EntityType<?>> PREDATORS = tag("predators");
        public static final TagKey<EntityType<?>> ENHANCED_ZOMBIES = tag("enhanced_zombies");

        private static TagKey<EntityType<?>> tag(String path) {
            return TagKey.create(Registries.ENTITY_TYPE, Matamoros.id(path));
        }
    }

    public static final class Effects {
        private Effects() {}

        public static final TagKey<MobEffect> ALWAYS_VISIBLE_EFFECTS = tag("always_visible_effects");

        private static TagKey<MobEffect> tag(String path) {
            return TagKey.create(Registries.MOB_EFFECT, Matamoros.id(path));
        }
    }

    public static final class DamageTypes {
        private DamageTypes() {}

        public static final TagKey<DamageType> BLOCKED_UNLESS_ENCHANTED = tag("blocked_unless_enchanted");

        private static TagKey<DamageType> tag(String path) {
            return TagKey.create(Registries.DAMAGE_TYPE, Matamoros.id(path));
        }
    }
}
