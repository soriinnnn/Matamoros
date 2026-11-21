package com.moros.feature.workstation.crafting.time;

import com.moros.feature.workstation.crafting.validation.CraftingTierValidator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import java.util.Map;

public final class CraftingDifficultyHandler {
    private static final float[] TIER_DIFFICULTY = {20.0F, 100.0F, 500.0F, 1000.0F, 5000.0F, 10000.0F};
    private static final Map<String, Float> MATERIAL_OVERRIDES = Map.of("gold", 750.0F, "silver", 750.0F, "ancient_metal", 2000.0F, "diamond", 7500.0F, "netherite", 10000.0F);
    private static final float MIN_DIFFICULTY = 20.0F;

    private CraftingDifficultyHandler() {}

    public static float getItemDifficulty(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0.0F;
        }
        String name = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        float baseDifficulty = getBaseDifficulty(stack, name);
        if (name.contains("nugget") || name.contains("shard")) {
            return baseDifficulty * 0.1F;
        }
        if (name.contains("block")) {
            return baseDifficulty * 9.0F;
        }
        return baseDifficulty;
    }

    private static float getBaseDifficulty(ItemStack stack, String name) {
        for (Map.Entry<String, Float> entry : MATERIAL_OVERRIDES.entrySet()) {
            if (name.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return getTierDifficulty(stack);
    }

    public static float getTierDifficulty(ItemStack stack) {
        int tier = CraftingTierValidator.getItemTier(stack);
        return TIER_DIFFICULTY[Math.clamp(tier, 0, TIER_DIFFICULTY.length - 1)];
    }

    public static float calculateDifficulty(CraftingContainer container) {
        double sum = 0.0D;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                sum += getItemDifficulty(stack);
            }
        }
        double raw = Math.log(sum) * Math.pow(sum, 0.64D);
        return (float) Math.max(MIN_DIFFICULTY, raw);
    }
}
