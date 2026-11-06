package com.moros.crafting.time;

import com.moros.config.ModConfig;
import com.moros.crafting.tier.CraftingTier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;

public final class CraftingSpeedCalculator {
    private CraftingSpeedCalculator() {}

    public static int calculateRequiredTicks(CraftingContainer container, CraftingTier tier, Player player) {
        float difficulty = CraftingDifficultyHandler.calculateDifficulty(container);
        float tierMultiplier = tier.getTimeMultiplier();
        float playerSpeed = getPlayerSpeed(player);
        float adjustedDifficulty = difficulty * tierMultiplier;
        return Math.max(1, Math.round(adjustedDifficulty / playerSpeed));
    }

    public static float getPlayerSpeed(Player player) {
        int effectiveLevel = Math.clamp(player.experienceLevel, 0, ModConfig.get().crafting.maxExperienceLevelForBonus);
        float multiplier = calculateMultiplier(effectiveLevel);
        return Math.max(0.1F, multiplier * ModConfig.get().crafting.globalSpeedMultiplier);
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
