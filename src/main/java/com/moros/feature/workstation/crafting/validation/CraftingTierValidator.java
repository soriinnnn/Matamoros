package com.moros.feature.workstation.crafting.validation;

import com.moros.foundation.tag.ModTags;
import com.moros.feature.workstation.crafting.tier.CraftingTier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public final class CraftingTierValidator {
    private static final List<TagKey<Item>> CRAFT_TIER_TAGS = List.of(
        ModTags.Items.CRAFT_TIER_1, 
        ModTags.Items.CRAFT_TIER_2, 
        ModTags.Items.CRAFT_TIER_3, 
        ModTags.Items.CRAFT_TIER_4, 
        ModTags.Items.CRAFT_TIER_5
    );

    private CraftingTierValidator() {}

    public static int getItemTier(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        for (int i = CRAFT_TIER_TAGS.size() - 1; i >= 0; i--) {
            if (stack.is(CRAFT_TIER_TAGS.get(i))) {
                return i + 1;
            }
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
