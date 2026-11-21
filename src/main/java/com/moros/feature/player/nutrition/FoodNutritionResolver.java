package com.moros.feature.player.nutrition;

import com.moros.config.ModConfig;
import com.moros.foundation.tag.CommonTags;
import com.moros.foundation.tag.ModTags;
import net.minecraft.world.item.ItemStack;

public final class FoodNutritionResolver {
    private FoodNutritionResolver() {}

    public static boolean isNeutral(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModTags.Items.FOODS_NEUTRAL);
    }
    
    public static boolean isHarmful(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModTags.Items.FOODS_HARMFUL);
    }
    
    public static int getPhytonutrientTicks(ItemStack stack) {
        if (isNeutral(stack)) {
            return 0;
        }
        if (isHarmful(stack)) {
            return -ModConfig.get().player.nutrition.phytonutrients.harmfulPenaltyTicks;
        }
        int phytonutrient = getItemPhytonutrientValue(stack);
        phytonutrient = tryApplyPhytonutrientMultiplier(stack, phytonutrient);
        return phytonutrient;
    }

    public static int getSugarTicks(ItemStack stack) {
        if (isNeutral(stack)) {
            return 0;
        }
        int sugar = getItemSugarValue(stack);
        sugar = tryApplySugarMultiplier(stack, sugar);
        return sugar;
    }
    
    private static int getItemPhytonutrientValue(ItemStack stack) {
        if (!stack.is(ModTags.Items.FOODS_PHYTONUTRIENTS)) {
            return 0;
        }
        if (stack.is(CommonTags.Items.FOODS_BERRIES)) {
            return ModConfig.get().player.nutrition.phytonutrients.berryTicks;
        }
        if (stack.is(CommonTags.Items.FOODS_FRUITS)) {
            return ModConfig.get().player.nutrition.phytonutrients.fruitTicks;
        }
        if (stack.is(CommonTags.Items.FOODS_VEGETABLES)) {
            return ModConfig.get().player.nutrition.phytonutrients.vegetableTicks;
        }
        if (stack.is(ModTags.Items.FOODS_SALADS)) {
            return ModConfig.get().player.nutrition.phytonutrients.saladTicks;
        }
        if (stack.is(ModTags.Items.FOODS_MEALS)) {
            return ModConfig.get().player.nutrition.phytonutrients.mealTicks;
        }
        if (stack.is(CommonTags.Items.FOODS_SOUPS)) {
            return ModConfig.get().player.nutrition.phytonutrients.soupTicks;
        }
        return ModConfig.get().player.nutrition.phytonutrients.defaultTicks;
    }
    
    private static int tryApplyPhytonutrientMultiplier(ItemStack stack, int phytonutrient) {
        if (stack.is(ModTags.Items.FOODS_HIGH_QUALITY)) {
           return Math.round(phytonutrient * ModConfig.get().player.nutrition.quality.highMultiplier);
        }
        if (stack.is(ModTags.Items.FOODS_BAD_QUALITY)) {
            return Math.round(phytonutrient * ModConfig.get().player.nutrition.quality.lowMultiplier);
        }
        return phytonutrient;
    }

    private static int tryApplySugarMultiplier(ItemStack stack, int sugar) {
        if (stack.is(ModTags.Items.FOODS_HIGH_SUGAR)) {
            return Math.round(sugar * ModConfig.get().player.nutrition.sugar.highMultiplier);
        }
        return sugar;
    }

    private static int getItemSugarValue(ItemStack stack) {
        if (!stack.is(ModTags.Items.FOODS_SUGAR)) {
            return 0;
        }
        if (stack.is(CommonTags.Items.FOODS_BERRIES)) {
            return ModConfig.get().player.nutrition.sugar.berrySugarTicks;
        }
        if (stack.is(CommonTags.Items.FOODS_FRUITS)) {
            return ModConfig.get().player.nutrition.sugar.fruitSugarTicks;
        }
        if (stack.is(ModTags.Items.FOODS_SWEETS)) {
            return ModConfig.get().player.nutrition.sugar.sweetTicks;
        }
        return ModConfig.get().player.nutrition.sugar.defaultTicks;
    }
}
