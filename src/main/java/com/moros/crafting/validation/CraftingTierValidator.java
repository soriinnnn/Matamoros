package com.moros.crafting.validation;

import com.moros.core.tag.ModTags;
import com.moros.crafting.tier.CraftingTier;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;

public final class CraftingTierValidator {
    private CraftingTierValidator() {}

    public static int getItemTier(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.is(ModTags.Items.CRAFT_TIER_5)) {
            return 5;
        }
        if (stack.is(ModTags.Items.CRAFT_TIER_4)) {
            return 4;
        }
        if (stack.is(ModTags.Items.CRAFT_TIER_3)) {
            return 3;
        }
        if (stack.is(ModTags.Items.CRAFT_TIER_2)) {
            return 2;
        }
        if (stack.is(ModTags.Items.CRAFT_TIER_1)) {
            return 1;
        }
        return 0;
    }

    public static int getRequiredTier(CraftingContainer container, ItemStack resultStack) {
        int maxTier = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack item = container.getItem(i);
            if (!item.isEmpty()) {
                maxTier = Math.max(maxTier, getItemTier(item));
            }
        }
        if (resultStack.is(ModTags.Items.CRAFTING_TABLES)) {
            maxTier = Math.max(0, maxTier - 1);
        }
        return maxTier;
    }

    public static boolean canCraft(CraftingTier currentTier, CraftingContainer container, ItemStack resultStack) {
        if (resultStack.isEmpty()) {
            return true;
        }
        return currentTier.getLevel() >= getRequiredTier(container, resultStack);
    }
}
