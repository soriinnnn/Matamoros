package com.moros.feature.world.loot;

import com.moros.foundation.registry.ModItems;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class ModLootHandler {
    private static final Map<ResourceKey<LootTable>, List<LootEntry>> extraLoot;

    static {
        extraLoot = Map.ofEntries(
            Map.entry(BuiltInLootTables.VILLAGE_PLAINS_HOUSE, List.of(
                entry(ModItems.BLUE_BERRY, 0.35F, 1, 4),
                entry(ModItems.ONION, 0.30F, 1, 3),
                entry(ModItems.TOMATO_SEEDS, 0.25F, 1, 3),
                entry(ModItems.TOMATO, 0.25F, 1, 3),
                entry(ModItems.CABBAGE_SEEDS, 0.25F, 1, 3),
                entry(ModItems.CABBAGE, 0.25F, 1, 3),
                entry(ModItems.RICE, 0.25F, 1, 3)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_DESERT_HOUSE, List.of(
                entry(ModItems.ONION, 0.25F, 1, 3),
                entry(ModItems.TOMATO_SEEDS, 0.25F, 1, 3)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_SAVANNA_HOUSE, List.of(
                entry(ModItems.ONION, 0.25F, 1, 3),
                entry(ModItems.TOMATO_SEEDS, 0.25F, 1, 3)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_TAIGA_HOUSE, List.of(
                entry(ModItems.BLUE_BERRY, 0.35F, 1, 4),
                entry(ModItems.ONION, 0.25F, 1, 3),
                entry(ModItems.CABBAGE, 0.25F, 1, 3)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_SNOWY_HOUSE, List.of(
                entry(ModItems.ONION, 0.25F, 1, 3),
                entry(ModItems.CABBAGE, 0.25F, 1, 3),
                entry(ModItems.PUMPKIN_SLICE, 0.25F, 1, 3)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_BUTCHER, List.of(
                entry(ModItems.BARBECUE_STICK, 0.20F, 1, 2),
                entry(ModItems.BACON_SANDWICH, 0.10F, 1),
                entry(ModItems.MUTTON_WRAP, 0.10F, 1)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_FISHER, List.of(
                entry(ModItems.RICE, 0.25F, 1, 3),
                entry(ModItems.KELP_ROLL_SLICE, 0.20F, 1, 3),
                entry(ModItems.TROPICAL_FISH_ROLL, 0.15F, 1, 2)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_ARMORER, List.of(
                entry(ModItems.COPPER_HELMET, 0.10F, 1),
                entry(ModItems.COPPER_BOOTS, 0.10F, 1),
                entry(ModItems.COPPER_HORSE_ARMOR, 0.08F, 1)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_WEAPONSMITH, List.of(
                entry(ModItems.COPPER_DAGGER, 0.15F, 1),
                entry(ModItems.SILVER_DAGGER, 0.08F, 1)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_TOOLSMITH, List.of(
                entry(ModItems.COPPER_HAMMER, 0.12F, 1),
                entry(ModItems.IRON_HAMMER, 0.05F, 1),
                entry(ModItems.COPPER_NUGGET, 0.20F, 2, 5)
            )),
            Map.entry(BuiltInLootTables.VILLAGE_TEMPLE, List.of(
                entry(ModItems.EMERALD_SHARD, 0.20F, 1, 2),
                entry(ModItems.MILK_BOTTLE, 0.20F, 1, 2)
            )),
            Map.entry(BuiltInLootTables.ABANDONED_MINESHAFT, List.of(
                entry(ModItems.BLUE_BERRY, 0.30F, 2, 5),
                entry(ModItems.ONION, 0.25F, 1, 4),
                entry(ModItems.TOMATO_SEEDS, 0.25F, 1, 4),
                entry(ModItems.CABBAGE_SEEDS, 0.25F, 1, 4),
                entry(ModItems.RICE, 0.25F, 1, 4),
                entry(ModItems.SILVER_NUGGET, 0.25F, 2, 5),
                entry(ModItems.COPPER_HAMMER, 0.08F, 1)
            )),
            Map.entry(BuiltInLootTables.SIMPLE_DUNGEON, List.of(
                entry(ModItems.ONION, 0.25F, 1, 4),
                entry(ModItems.TOMATO_SEEDS, 0.25F, 1, 4),
                entry(ModItems.CABBAGE_SEEDS, 0.25F, 1, 4),
                entry(ModItems.RICE, 0.25F, 1, 4),
                entry(ModItems.SILVER_NUGGET, 0.20F, 2, 4),
                entry(ModItems.SILVER_DAGGER, 0.06F, 1),
                entry(ModItems.COPPER_HORSE_ARMOR, 0.10F, 1)
            )),
            Map.entry(BuiltInLootTables.DESERT_PYRAMID, List.of(
                entry(ModItems.SILVER_NUGGET, 0.25F, 2, 5),
                entry(ModItems.ANCIENT_METAL_NUGGET, 0.15F, 1, 3),
                entry(ModItems.EMERALD_SHARD, 0.18F, 1, 3),
                entry(ModItems.DIAMOND_SHARD, 0.10F, 1, 2),
                entry(ModItems.COPPER_HORSE_ARMOR, 0.10F, 1)
            )),
            Map.entry(BuiltInLootTables.JUNGLE_TEMPLE, List.of(
                entry(ModItems.SILVER_NUGGET, 0.25F, 2, 5),
                entry(ModItems.ANCIENT_METAL_NUGGET, 0.15F, 1, 3),
                entry(ModItems.EMERALD_SHARD, 0.18F, 1, 3)
            )),
            Map.entry(BuiltInLootTables.UNDERWATER_RUIN_BIG, List.of(
                entry(ModItems.ANCIENT_METAL_NUGGET, 0.15F, 1, 3)
            )),
            Map.entry(BuiltInLootTables.SHIPWRECK_SUPPLY, List.of(
                entry(ModItems.RICE, 0.25F, 1, 3),
                entry(ModItems.KELP_ROLL_SLICE, 0.20F, 1, 3),
                entry(ModItems.TROPICAL_FISH_ROLL, 0.15F, 1, 2),
                entry(ModItems.COPPER_NUGGET, 0.20F, 2, 5)
            )),
            Map.entry(BuiltInLootTables.IGLOO_CHEST, List.of(
                entry(ModItems.CHICKEN_SOUP, 0.25F, 1),
                entry(ModItems.MILK_BOTTLE, 0.20F, 1, 2)
            )),
            Map.entry(BuiltInLootTables.PILLAGER_OUTPOST, List.of(
                entry(ModItems.SILVER_NUGGET, 0.25F, 2, 5),
                entry(ModItems.SILVER_INGOT, 0.10F, 1),
                entry(ModItems.EMERALD_SHARD, 0.15F, 1, 3),
                entry(ModItems.COPPER_CHESTPLATE, 0.06F, 1),
                entry(ModItems.COPPER_LEGGINGS, 0.06F, 1),
                entry(ModItems.SPLASH_MILK_BOTTLE, 0.15F, 1),
                entry(ModItems.MILK_ARROW, 0.20F, 2, 5)
            )),
            Map.entry(BuiltInLootTables.WOODLAND_MANSION, List.of(
                entry(ModItems.SPLASH_MILK_BOTTLE, 0.15F, 1),
                entry(ModItems.MILK_ARROW, 0.20F, 2, 5)
            )),
            Map.entry(BuiltInLootTables.NETHER_BRIDGE, List.of(
                entry(ModItems.MITHRIL_NUGGET, 0.25F, 2, 4),
                entry(ModItems.MITHRIL_INGOT, 0.08F, 1),
                entry(ModItems.DIAMOND_SHARD, 0.15F, 1, 2)
            )),
            Map.entry(BuiltInLootTables.BASTION_OTHER, List.of(
                entry(ModItems.MITHRIL_NUGGET, 0.25F, 2, 4)
            )),
            Map.entry(BuiltInLootTables.BASTION_BRIDGE, List.of(
                entry(ModItems.MITHRIL_NUGGET, 0.25F, 2, 4)
            )),
            Map.entry(BuiltInLootTables.BASTION_HOGLIN_STABLE, List.of(
                entry(ModItems.MITHRIL_NUGGET, 0.25F, 2, 4)
            )),
            Map.entry(BuiltInLootTables.BASTION_TREASURE, List.of(
                entry(ModItems.MITHRIL_NUGGET, 0.40F, 3, 6),
                entry(ModItems.MITHRIL_INGOT, 0.18F, 1),
                entry(ModItems.ADAMANTIUM_NUGGET, 0.25F, 1, 3),
                entry(ModItems.ADAMANTIUM_INGOT, 0.05F, 1)
            )));
    }

    public static void initialize() {
        LootTableEvents.MODIFY.register(ModLootHandler::registerLoot);
    }

    private static void registerLoot(ResourceKey<LootTable> key, LootTable.Builder tableBuilder, LootTableSource source, HolderLookup.Provider registries) {
        if (!source.isBuiltin()) {
            return;
        }
        List<LootEntry> entries = extraLoot.get(key);
        if (entries == null) {
            return;
        }
        for (LootEntry entry : entries) {
            addExtraLoot(tableBuilder, entry);
        }
    }

    private static void addExtraLoot(LootTable.Builder tableBuilder, LootEntry entry) {
        LootPoolSingletonContainer.Builder<?> itemEntry = LootItem.lootTableItem(entry.item());
        if (entry.minCount() != 1 || entry.maxCount() != 1) {
            if (entry.minCount() == entry.maxCount()) {
                itemEntry.apply(SetItemCountFunction.setCount(ConstantValue.exactly((float) entry.minCount())));
            }
            else {
                itemEntry.apply(SetItemCountFunction.setCount(UniformGenerator.between((float) entry.minCount(), (float) entry.maxCount())));
            }
        }
        tableBuilder.withPool(LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1.0F))
            .when(LootItemRandomChanceCondition.randomChance(entry.chance()))
            .add(itemEntry));
    }

    private static LootEntry entry(Item item, float chance, int count) {
        return new LootEntry(item, chance, count, count);
    }

    private static LootEntry entry(Item item, float chance, int minCount, int maxCount) {
        return new LootEntry(item, chance, minCount, maxCount);
    }
}
