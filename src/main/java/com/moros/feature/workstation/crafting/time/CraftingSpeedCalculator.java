package com.moros.feature.workstation.crafting.time;

import com.moros.config.ModConfig;
import com.moros.feature.workstation.crafting.tier.CraftingTier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;

public final class CraftingSpeedCalculator {
    private static final float MIN_SPEED = 0.1F;
    private static final int MIN_TICKS = 1;

    private CraftingSpeedCalculator() {}

    public static int calculateRequiredTicks(CraftingContainer container, CraftingTier tier, Player player) {
        float difficulty = CraftingDifficultyHandler.calculateDifficulty(container);
        float speed = Math.max(MIN_SPEED, calculateSpeedMultiplier(player.experienceLevel));
        float factor = tier.getTimeMultiplier() / speed;
        return Math.max(MIN_TICKS, Math.round(difficulty * factor));
    }

    private static float calculateSpeedMultiplier(int experienceLevel) {
        int effectiveLevel = Math.clamp(experienceLevel, 0, ModConfig.get().crafting.maxExperienceLevelForBonus);
        float multiplier = calculateMultiplier(effectiveLevel);
        return multiplier * ModConfig.get().crafting.globalSpeedMultiplier;
    }

    private static float calculateMultiplier(int level) {
        float xpMultiplier;
        if (level <= ModConfig.get().crafting.earlySpeedBonusMaxLevel) {
            xpMultiplier = level * ModConfig.get().crafting.earlySpeedBonusPerLevel;
        }
        else {
            xpMultiplier = (ModConfig.get().crafting.earlySpeedBonusMaxLevel * ModConfig.get().crafting.earlySpeedBonusPerLevel) +
                    ((level - ModConfig.get().crafting.earlySpeedBonusMaxLevel) * ModConfig.get().crafting.lateSpeedBonusPerLevel);
        }
        return ModConfig.get().crafting.baseSpeedMultiplier + xpMultiplier;
    }
}
