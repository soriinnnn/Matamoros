package com.moros.anvil.cost;

import com.moros.config.AnvilConfig;
import com.moros.config.ModConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class AnvilCostCalculator {
    private AnvilCostCalculator() {}

    public static int calculate(ItemStack input1, ItemStack input2, ItemStack result, int repairUnitsUsed, String newItemName) {
        if (result.isEmpty()) {
            return 0;
        }
        AnvilConfig.Costs costs = ModConfig.get().anvil.costs;
        int totalCost = 0;

        boolean isRenamed = false;
        if (newItemName != null && !newItemName.isBlank()) {
            if (!newItemName.equals(input1.getHoverName().getString())) {
                isRenamed = true;
            }
        } 
        else if (input1.has(DataComponents.CUSTOM_NAME)) {
            isRenamed = true;
        }
        if (isRenamed) {
            totalCost += costs.rename;
        }

        if (repairUnitsUsed > 0) {
            totalCost += repairUnitsUsed * costs.materialRepairPerUnit;
        }
        if (repairUnitsUsed == 0 && !input2.isEmpty() && input1.is(input2.getItem()) && input1.isDamageableItem()) {
            if (result.getDamageValue() < input1.getDamageValue()) {
                totalCost += costs.itemMergeRepair;
            }
        }

        ItemEnchantments in1Enchantments = EnchantmentHelper.getEnchantmentsForCrafting(input1);
        ItemEnchantments outEnchantments = EnchantmentHelper.getEnchantmentsForCrafting(result);
        boolean isBookMerge = input1.is(Items.ENCHANTED_BOOK) && input2.is(Items.ENCHANTED_BOOK);
        for (Holder<Enchantment> holder : outEnchantments.keySet()) {
            int outLevel = outEnchantments.getLevel(holder);
            int inLevel = in1Enchantments.getLevel(holder);
            if (outLevel > inLevel) {
                if (isBookMerge && inLevel > 0 && outLevel == inLevel + 1) {
                    totalCost += costs.bookMergeUpgrade;
                } 
                else {
                    totalCost += getEnchantmentCost(holder, outLevel, costs);
                }
            }
        }

        return totalCost;
    }

    private static int getEnchantmentCost(Holder<Enchantment> holder, int level, AnvilConfig.Costs costs) {
        Enchantment enchantment = holder.value();
        String path = holder.unwrapKey().map(key -> key.location().getPath()).orElse("");

        if (path.equals("silk_touch") || path.equals("infinity") || path.equals("mending")
                || path.equals("channeling") || path.equals("wind_burst") || path.equals("swift_sneak")
                || enchantment.getAnvilCost() >= 8) {
            return costs.highValueEnchantment;
        }

        return switch (level) {
            case 1 -> costs.enchantmentLevel1;
            case 2 -> costs.enchantmentLevel2;
            case 3 -> costs.enchantmentLevel3;
            case 4 -> costs.enchantmentLevel4;
            default -> costs.enchantmentLevel5Plus;
        };
    }
}
