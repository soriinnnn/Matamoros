package com.moros.furnace.tier;

import net.minecraft.world.level.block.Block;

public enum FurnaceTier {
    BRICK(1, 160, 1.0f),
    STONE(2, 160, 1.0f),
    DEEPSLATE(3, 128, 0.75f),
    NETHERRACK(4, 106, 0.5f);

    private final int heatLevel;
    private final int cookTime;
    private final float fuelBurnMultiplier;

    FurnaceTier(int heatLevel, int cookTime, float fuelBurnMultiplier) {
        this.heatLevel = heatLevel;
        this.cookTime = cookTime;
        this.fuelBurnMultiplier = fuelBurnMultiplier;
    }

    public int getHeatLevel() {
        return heatLevel;
    }

    public int getCookTime() {
        return cookTime;
    }

    public int getFuelBurnTime(int vanillaFuelTime) {
        if (vanillaFuelTime <= 0) {
            return 0;
        }
        return Math.max(1, Math.round(vanillaFuelTime * fuelBurnMultiplier));
    }

    public static FurnaceTier of(Block block) {
        if (block instanceof TieredFurnace tiered) {
            return tiered.getTier();
        }
        return STONE;
    }
}
