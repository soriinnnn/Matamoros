package com.moros.feature.workstation.furnace.tier;

import net.minecraft.world.level.block.Block;

public enum FurnaceTier {
    BRICK(1, 1.0f),
    STONE(2, 1.0f),
    DEEPSLATE(3, 0.75f),
    NETHERRACK(4, 0.5f);

    private final int heatLevel;
    private final float timeMultiplier;

    FurnaceTier(int heatLevel, float timeMultiplier) {
        this.heatLevel = heatLevel;
        this.timeMultiplier = timeMultiplier;
    }

    public int getHeatLevel() {
        return heatLevel;
    }

    public int getCookTime(int cookTime) {
        if (cookTime <= 0) {
            return 0;
        }
        return Math.max(1, Math.round(cookTime * timeMultiplier));
    }

    public int getFuelBurnTime(int fuelTime) {
        if (fuelTime <= 0) {
            return 0;
        }
        return Math.max(1, Math.round(fuelTime * timeMultiplier));
    }

    public static FurnaceTier of(Block block) {
        if (block instanceof TieredFurnace tiered) {
            return tiered.getTier();
        }
        return STONE;
    }

    public static FurnaceTier of(int heatLevel) {
        for (FurnaceTier tier : values()) {
            if (tier.heatLevel == heatLevel) {
                return tier;
            }
        }
        return STONE;
    }
}
