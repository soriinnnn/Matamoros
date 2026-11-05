package com.moros.crafting.time;

import com.moros.config.CraftingConfig;
import com.moros.config.ModConfig;
import com.moros.crafting.tier.CraftingTier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;

public final class CraftingSpeedCalculator {
    private CraftingSpeedCalculator() {}

    public static float getPlayerSpeed(Player player) {
        CraftingConfig config = ModConfig.get().crafting;
        int effectiveLevel = Math.clamp(player.experienceLevel, 0, config.maxExperienceLevelForBonus);
        float speed = config.baseSpeed + (effectiveLevel * config.experienceBonusPerLevel);
        return Math.max(0.1F, speed * config.globalSpeedMultiplier);
    }

    public static int calculateRequiredTicks(CraftingContainer container, CraftingTier tier, Player player) {
        float difficulty = CraftingDifficultyHandler.calculateDifficulty(container);
        float tierMultiplier = tier.getTimeMultiplier();
        float playerSpeed = getPlayerSpeed(player);
        float adjustedDifficulty = difficulty * tierMultiplier;
        return Math.max(1, Math.round(adjustedDifficulty / playerSpeed));
    }
}
