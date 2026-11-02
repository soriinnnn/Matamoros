package com.moros.equipment.combat;

import com.moros.config.ModConfig;
import com.moros.config.ToolsConfig;
import net.minecraft.world.entity.player.Player;

public final class ExperienceDamageHandler {
    private ExperienceDamageHandler() {}

    public static float calculateMultiplier(int experienceLevel) {
        if (experienceLevel <= 0) {
            return 1.0F;
        }
        ToolsConfig.CombatConfig config = ModConfig.get().tools.combat;
        float bonus;
        if (experienceLevel <= config.earlyDamageBonusMaxLevel) {
            bonus = experienceLevel * config.earlyDamageBonusPerLevel;
        } 
        else {
            bonus = (config.earlyDamageBonusMaxLevel * config.earlyDamageBonusPerLevel) + ((experienceLevel - config.earlyDamageBonusMaxLevel) * config.lateDamageBonusPerLevel);
        }
        bonus = Math.min(bonus, config.maxDamageBonusMultiplier);
        return 1.0F + bonus;
    }

    public static float applyDamageBonus(Player player, float damage) {
        if (damage <= 0.0F) {
            return damage;
        }
        return damage * calculateMultiplier(player.experienceLevel);
    }
}
