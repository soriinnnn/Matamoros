package com.moros.mining.speed;

import com.moros.config.ModConfig;
import com.moros.mining.requirement.ToolRequirementHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public final class MiningSpeedHandler {
    private MiningSpeedHandler() {}

    public static float calculateDestroySpeed(Player player, BlockState state, float baseSpeed) {
        if (player.isCreative() || baseSpeed <= 0.0F) {
            return baseSpeed;
        }

        float globalMultiplier = ModConfig.get().tools.mining.globalMiningSpeedMultiplier;
        int xpLevelBonus = Math.min(player.experienceLevel, ModConfig.get().tools.mining.maxExperienceLevelForBonus);
        float xpMultiplier = 1.0F + (xpLevelBonus * ModConfig.get().tools.mining.experienceSpeedMultiplierPerLevel);

        float speed = baseSpeed * (globalMultiplier * xpMultiplier);
        if (!ToolRequirementHandler.canHarvest(player.getMainHandItem(), state)) {
            float incorrectMultiplier = ModConfig.get().tools.mining.incorrectHarvestSpeedMultiplier;
            speed *= incorrectMultiplier;
        }
        return speed;
    }
}
