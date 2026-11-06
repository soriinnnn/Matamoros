package com.moros.core.world.loot;

import com.moros.core.item.ModItems;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class ModLootHandler {
    public static void initialize() {
        LootTableEvents.MODIFY.register(ModLootHandler::registerBlueBerry);
    }

    private static void registerBlueBerry(ResourceKey<LootTable> key, LootTable.Builder tableBuilder, LootTableSource source, HolderLookup.Provider registries) {
        if (!source.isBuiltin()) {
            return;
        }
        if (BuiltInLootTables.VILLAGE_PLAINS_HOUSE.equals(key)) {
            LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(0.35F))
                .add(LootItem.lootTableItem(ModItems.BLUE_BERRY)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 4.0F))));
            tableBuilder.withPool(pool);
        } 
        else if (BuiltInLootTables.ABANDONED_MINESHAFT.equals(key)) {
            LootPool.Builder pool = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(0.30F))
                .add(LootItem.lootTableItem(ModItems.BLUE_BERRY)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 5.0F))));
            tableBuilder.withPool(pool);
        }
    }
}
