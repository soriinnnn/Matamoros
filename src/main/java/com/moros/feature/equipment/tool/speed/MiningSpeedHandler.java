package com.moros.feature.equipment.tool.speed;

import com.moros.config.ModConfig;
import com.moros.feature.equipment.tool.requirement.ToolRequirementHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public final class MiningSpeedHandler {
    private MiningSpeedHandler() {}

    public static float calculateSpeed(Player player, BlockState state, float baseSpeed) {
        if (player.isCreative() || baseSpeed <= 0.0F) {
            return baseSpeed;
        }
        
        int effectiveLevel = Math.clamp(player.experienceLevel, 0, ModConfig.get().tools.mining.maxExperienceLevelForBonus);
        float speed = baseSpeed * calculateMultiplier(effectiveLevel) * ModConfig.get().tools.mining.globalSpeedMultiplier;
        
        if (!ToolRequirementHandler.canHarvest(player.getMainHandItem(), state)) {
            float incorrectMultiplier = ModConfig.get().tools.mining.incorrectHarvestSpeedMultiplier;
            speed *= incorrectMultiplier;
        }
        return speed;
    }
    
    private static float calculateMultiplier(int level) {
        float xpMultiplier;
        if (level <= ModConfig.get().tools.mining.earlySpeedBonusMaxLevel) {
            xpMultiplier = level * ModConfig.get().tools.mining.earlySpeedBonusPerLevel;
        }
        else {
            xpMultiplier = (ModConfig.get().tools.mining.earlySpeedBonusMaxLevel * ModConfig.get().tools.mining.earlySpeedBonusPerLevel) + 
                ((level - ModConfig.get().tools.mining.earlySpeedBonusMaxLevel) * ModConfig.get().tools.mining.lateSpeedBonusPerLevel);
        }
        return ModConfig.get().tools.mining.baseSpeedMultiplier + xpMultiplier;
    }
}
