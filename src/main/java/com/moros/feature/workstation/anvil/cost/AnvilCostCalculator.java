package com.moros.feature.workstation.anvil.cost;

import com.moros.config.ModConfig;
import com.moros.foundation.tag.ModTags;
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
        return renameCost(input1, newItemName) + materialRepairCost(repairUnitsUsed) + mergeRepairCost(input1, input2, result, repairUnitsUsed) + enchantmentCost(input1, input2, result);
    }
    
    private static int renameCost(ItemStack input, String newName) {
        return isRenamed(input, newName) ? ModConfig.get().anvil.costs.rename : 0;
    }

    private static int materialRepairCost(int repairUnitsUsed) {
        if (repairUnitsUsed < 0) {
            return 0;
        }
        return repairUnitsUsed * ModConfig.get().anvil.costs.itemMaterialRepair;
    }

    private static int mergeRepairCost(ItemStack input1, ItemStack input2, ItemStack result, int repairUnitsUsed) {
        boolean canMerge = repairUnitsUsed == 0 && !input2.isEmpty() && input1.isDamageableItem() && input1.is(input2.getItem());
        boolean isRepaired = result.getDamageValue() < input1.getDamageValue();
        return canMerge && isRepaired ? ModConfig.get().anvil.costs.itemMergeRepair : 0;
    }

    private static int enchantmentCost(ItemStack input1, ItemStack input2, ItemStack result) {
        ItemEnchantments before = EnchantmentHelper.getEnchantmentsForCrafting(input1);
        ItemEnchantments after = EnchantmentHelper.getEnchantmentsForCrafting(result);
        boolean canMerge = input1.is(Items.ENCHANTED_BOOK) && input2.is(Items.ENCHANTED_BOOK);

        int total = 0;
        for (Holder<Enchantment> holder : after.keySet()) {
            int beforeLevel = before.getLevel(holder);
            int afterLevel = after.getLevel(holder);
            if (afterLevel <= beforeLevel) {
                continue;
            }
            boolean canUpgrade = canMerge && beforeLevel > 0 && afterLevel == beforeLevel + 1;
            total += canUpgrade ? ModConfig.get().anvil.costs.bookMergeUpgrade : getEnchantmentCost(holder, afterLevel);
        }
        return total;
    }
    
    private static boolean isRenamed(ItemStack input, String newName) {
        if (newName == null || newName.isBlank()) {
            return input.has(DataComponents.CUSTOM_NAME);
        }
        return !newName.equals(input.getHoverName().getString());
    }
    
    private static boolean isUnique(Holder<Enchantment> holder) {
        return holder.is(ModTags.Enchantments.UNIQUE_ENCHANTMENTS);
    }

    private static int getEnchantmentCost(Holder<Enchantment> holder, int level) {
        if (isUnique(holder)) {
            return ModConfig.get().anvil.costs.uniqueEnchantment;
        }
        if (level == 1) {
            return ModConfig.get().anvil.costs.enchantmentLevel1;
        }
        if (level == 2) {
            return ModConfig.get().anvil.costs.enchantmentLevel2;
        }
        if (level == 3) {
            return ModConfig.get().anvil.costs.enchantmentLevel3;
        }
        if (level == 4) {
            return ModConfig.get().anvil.costs.enchantmentLevel4;
        }
        return ModConfig.get().anvil.costs.enchantmentLevel5;
    }
}
