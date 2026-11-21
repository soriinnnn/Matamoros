package com.moros.feature.workstation.furnace.heat;

import com.moros.feature.workstation.furnace.tier.FurnaceTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public enum FurnaceRejectionReason {
    NONE(null),
    FURNACE_TIER_TOO_LOW("info.need.advance.furnace"),
    UNSUPPORTED_FUEL("info.furnace.fuel.unsupported"),
    INSUFFICIENT_FUEL_HEAT("info.need.higher.heat");

    private final String translationKey;

    FurnaceRejectionReason(String translationKey) {
        this.translationKey = translationKey;
    }

    public Component getMessage() {
        return translationKey == null ? Component.empty() : Component.translatable(translationKey);
    }

    public static FurnaceRejectionReason checkRejectionReason(FurnaceTier tier, ItemStack input, ItemStack fuel, int activeFuelHeat) {
        int tierHeat = tier.getHeatLevel();
        int fuelHeat = FurnaceHeatManager.getFuelHeatLevel(fuel);

        if (fuelHeat > tierHeat) {
            return FurnaceRejectionReason.UNSUPPORTED_FUEL;
        }
        if (input.isEmpty()) {
            return FurnaceRejectionReason.NONE;
        }

        int requiredHeat = FurnaceHeatManager.getItemHeatRequirement(input);
        if (requiredHeat > tierHeat) {
            return FurnaceRejectionReason.FURNACE_TIER_TOO_LOW;
        }

        boolean burning = activeFuelHeat > FurnaceHeatManager.NO_HEAT;
        boolean tooCold = burning ? activeFuelHeat < requiredHeat : fuelHeat > FurnaceHeatManager.NO_HEAT && fuelHeat < requiredHeat;
        if (tooCold) {
            return FurnaceRejectionReason.INSUFFICIENT_FUEL_HEAT;
        }
        
        return FurnaceRejectionReason.NONE;
    }
}
