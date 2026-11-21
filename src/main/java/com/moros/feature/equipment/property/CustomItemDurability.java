package com.moros.feature.equipment.property;
import com.moros.foundation.registry.ModItems;

import com.moros.Matamoros;
import com.moros.config.DurabilityConfig;
import com.moros.config.ModConfig;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class CustomItemDurability {
    private CustomItemDurability() {}

    private static final Map<Item, Integer> ITEMS_DURABILITY = new LinkedHashMap<>();

    public static void initialize() {
        populateItemsDurability();
        DefaultItemComponentEvents.MODIFY.register(context -> {
            for (Map.Entry<Item, Integer> entry : ITEMS_DURABILITY.entrySet()) {
                context.modify(entry.getKey(), builder -> builder.set(DataComponents.MAX_DAMAGE, entry.getValue()));
            }
        });
        Matamoros.LOGGER.info("Registered durability modifications");
    }

    private static void populateItemsDurability() {
        DurabilityConfig.Materials materials = ModConfig.get().durability.materials;
        float chainmailMultiplier = ModConfig.get().durability.armor.chainmailMultiplier;

        registerToolSet(materials.wood, Items.WOODEN_SHOVEL, Items.WOODEN_SWORD, Items.WOODEN_HOE, Items.WOODEN_PICKAXE, Items.WOODEN_AXE);
        registerToolSet(materials.stone, Items.STONE_SHOVEL, Items.STONE_SWORD, Items.STONE_HOE, Items.STONE_PICKAXE, Items.STONE_AXE);
        registerToolSet(materials.copper, ModItems.COPPER_DAGGER, ModItems.COPPER_SHOVEL, ModItems.COPPER_SWORD, ModItems.COPPER_HOE, ModItems.COPPER_PICKAXE, ModItems.COPPER_AXE, ModItems.COPPER_HAMMER);
        registerToolSet(materials.gold, ModItems.GOLD_DAGGER, Items.GOLDEN_SHOVEL, Items.GOLDEN_SWORD, Items.GOLDEN_HOE, Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE, ModItems.GOLD_HAMMER);
        registerToolSet(materials.iron, ModItems.IRON_DAGGER, Items.IRON_SHOVEL, Items.IRON_SWORD, Items.IRON_HOE, Items.IRON_PICKAXE, Items.IRON_AXE, ModItems.IRON_HAMMER);
        registerToolSet(materials.diamond, Items.DIAMOND_SHOVEL, Items.DIAMOND_SWORD, Items.DIAMOND_HOE, Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE);
        registerToolSet(materials.netherite, Items.NETHERITE_SHOVEL, Items.NETHERITE_SWORD, Items.NETHERITE_HOE, Items.NETHERITE_PICKAXE, Items.NETHERITE_AXE);
        registerToolSet(materials.silver, ModItems.SILVER_DAGGER, ModItems.SILVER_SHOVEL, ModItems.SILVER_SWORD, ModItems.SILVER_HOE, ModItems.SILVER_PICKAXE, ModItems.SILVER_AXE, ModItems.SILVER_HAMMER);
        registerToolSet(materials.mithril, ModItems.MITHRIL_DAGGER, ModItems.MITHRIL_SHOVEL, ModItems.MITHRIL_SWORD, ModItems.MITHRIL_HOE, ModItems.MITHRIL_PICKAXE, ModItems.MITHRIL_AXE, ModItems.MITHRIL_HAMMER);
        registerToolSet(materials.adamantium, ModItems.ADAMANTIUM_DAGGER, ModItems.ADAMANTIUM_SHOVEL, ModItems.ADAMANTIUM_SWORD, ModItems.ADAMANTIUM_HOE, ModItems.ADAMANTIUM_PICKAXE, ModItems.ADAMANTIUM_AXE, ModItems.ADAMANTIUM_HAMMER);

        registerArmorSet(materials.leather, Items.LEATHER_BOOTS, Items.LEATHER_LEGGINGS, Items.LEATHER_CHESTPLATE, Items.LEATHER_HELMET);
        registerArmorSet(materials.copper, ModItems.COPPER_BOOTS, ModItems.COPPER_LEGGINGS, ModItems.COPPER_CHESTPLATE, ModItems.COPPER_HELMET);
        registerArmorSet(materials.gold, Items.GOLDEN_BOOTS, Items.GOLDEN_LEGGINGS, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_HELMET);
        registerArmorSet(materials.iron, Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET);
        registerArmorSet(materials.diamond, Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET);
        registerArmorSet(materials.netherite, Items.NETHERITE_BOOTS, Items.NETHERITE_LEGGINGS, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_HELMET);
        registerArmorSet(materials.mithril, ModItems.MITHRIL_BOOTS, ModItems.MITHRIL_LEGGINGS, ModItems.MITHRIL_CHESTPLATE, ModItems.MITHRIL_HELMET);

        registerArmorSet(Math.round(materials.iron * chainmailMultiplier), Items.CHAINMAIL_BOOTS, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_HELMET);
        registerArmorSet(Math.round(materials.ancientMetal * chainmailMultiplier), ModItems.ANCIENT_METAL_CHAINMAIL_BOOTS, ModItems.ANCIENT_METAL_CHAINMAIL_LEGGINGS, ModItems.ANCIENT_METAL_CHAINMAIL_CHESTPLATE, ModItems.ANCIENT_METAL_CHAINMAIL_HELMET);

        override(ModItems.FLINT_KNIFE, materials.flint);
        override(ModItems.FLINT_SHOVEL, materials.flint);
        override(ModItems.FLINT_HATCHET, materials.flint);
        override(ModItems.FLINT_AXE, materials.flint * 2);

        override(Items.BOW, 128);
        override(Items.CROSSBOW, 256);
        override(Items.MACE, 1024);
        override(Items.TRIDENT, 512);
        override(Items.SHIELD, 128);
        override(Items.TURTLE_HELMET, 256);
        override(Items.ELYTRA, 512);

        override(Items.BRUSH, 64);
        override(Items.SHEARS, 64);
        override(Items.FISHING_ROD, 64);
        override(Items.CARROT_ON_A_STICK, 64);
        override(Items.WARPED_FUNGUS_ON_A_STICK, 64);
        override(Items.FLINT_AND_STEEL, 32);
    }

    private static void registerToolSet(int baseUnit, Item shovel, Item sword, Item hoe, Item pickaxe, Item axe) {
        ITEMS_DURABILITY.put(shovel, baseUnit);
        ITEMS_DURABILITY.put(sword, baseUnit * 2);
        ITEMS_DURABILITY.put(hoe, baseUnit * 2);
        ITEMS_DURABILITY.put(pickaxe, baseUnit * 3);
        ITEMS_DURABILITY.put(axe, baseUnit * 3);
    }

    private static void registerToolSet(int baseUnit, Item dagger, Item shovel, Item sword, Item hoe, Item pickaxe, Item axe, Item hammer) {
        registerToolSet(baseUnit, shovel, sword, hoe, pickaxe, axe);
        ITEMS_DURABILITY.put(dagger, baseUnit);
        ITEMS_DURABILITY.put(hammer, baseUnit * 5);
    }

    private static void registerArmorSet(int baseUnit, Item boots, Item leggings, Item chestplate, Item helmet) {
        float globalMultiplier = ModConfig.get().durability.armor.globalMultiplier;
        DurabilityConfig.PieceMultipliers pieceMultipliers = ModConfig.get().durability.armor.pieceMultipliers;
        ITEMS_DURABILITY.put(boots, Math.round(baseUnit * pieceMultipliers.boots * globalMultiplier));
        ITEMS_DURABILITY.put(helmet, Math.round(baseUnit * pieceMultipliers.helmet * globalMultiplier));
        ITEMS_DURABILITY.put(leggings, Math.round(baseUnit * pieceMultipliers.leggings * globalMultiplier));
        ITEMS_DURABILITY.put(chestplate, Math.round(baseUnit * pieceMultipliers.chestplate * globalMultiplier));
    }

    private static void override(Item item, int durability) {
        ITEMS_DURABILITY.put(item, durability);
    }
}
