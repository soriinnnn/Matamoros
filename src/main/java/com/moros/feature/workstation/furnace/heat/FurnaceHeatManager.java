package com.moros.feature.workstation.furnace.heat;

import com.moros.foundation.tag.ModTags;
import com.moros.feature.workstation.furnace.tier.FurnaceTier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public final class FurnaceHeatManager {
    public static final int NO_HEAT = -1;

    private FurnaceHeatManager() {}

    public static int getItemHeatRequirement(ItemStack stack) {
        if (stack.isEmpty()) {
            return NO_HEAT;
        }
        if (stack.is(ModTags.Items.ITEM_HEAT_TIER_4)) {
            return 4;
        }
        if (stack.is(ModTags.Items.ITEM_HEAT_TIER_3)) {
            return 3;
        }
        if (stack.is(ModTags.Items.ITEM_HEAT_TIER_2)) {
            return 2;
        }
        if (stack.is(ModTags.Items.ITEM_HEAT_TIER_1)) {
            return 1;
        }
        return 0;
    }

    public static int getFuelHeatLevel(ItemStack fuel) {
        if (fuel.isEmpty() || !AbstractFurnaceBlockEntity.isFuel(fuel)) {
            return NO_HEAT;
        }
        if (fuel.is(ModTags.Items.FUEL_HEAT_TIER_4)) {
            return 4;
        }
        if (fuel.is(ModTags.Items.FUEL_HEAT_TIER_3)) {
            return 3;
        }
        if (fuel.is(ModTags.Items.FUEL_HEAT_TIER_2)) {
            return 2;
        }
        if (fuel.is(ModTags.Items.FUEL_HEAT_TIER_1)) {
            return 1;
        }
        return 0;
    }

    public static boolean canFurnaceUseFuel(FurnaceTier tier, ItemStack fuel) {
        if (fuel.isEmpty()) {
            return false;
        }
        int fuelHeat = getFuelHeatLevel(fuel);
        return fuelHeat >= 0 && fuelHeat <= tier.getHeatLevel();
    }

    public static boolean canSmelt(FurnaceTier tier, ItemStack input, int fuelHeatLevel) {
        if (input.isEmpty()) {
            return false;
        }
        int requiredHeat = getItemHeatRequirement(input);
        return tier.getHeatLevel() >= requiredHeat && fuelHeatLevel >= requiredHeat;
    }

    public static int getBurnDuration(FurnaceTier tier, ItemStack input, ItemStack fuel) {
        if (!FurnaceHeatManager.canFurnaceUseFuel(tier, fuel)) {
            return 0;
        }
        int fuelHeat = FurnaceHeatManager.getFuelHeatLevel(fuel);
        if (!FurnaceHeatManager.canSmelt(tier, input, fuelHeat)) {
            return 0;
        }
        int baseDuration = AbstractFurnaceBlockEntity.getFuel().getOrDefault(fuel.getItem(), 0);
        return tier.getFuelBurnTime(baseDuration);
    }
}
