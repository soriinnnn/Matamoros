package com.moros.equipment.combat;

import com.moros.config.ModConfig;
import net.minecraft.world.entity.player.Player;

public final class ExperienceDamageHandler {
    private ExperienceDamageHandler() {}

    public static float calculateMultiplier(int experienceLevel) {
        int effectiveLevel = Math.clamp(experienceLevel, 0,  ModConfig.get().tools.combat.maxExperienceLevelForBonus);
        
        float xpMultiplier;
        if (effectiveLevel <= ModConfig.get().tools.combat.earlyDamageBonusMaxLevel) {
            xpMultiplier = effectiveLevel * ModConfig.get().tools.combat.earlyDamageBonusPerLevel;
        } 
        else {
            xpMultiplier = (ModConfig.get().tools.combat.earlyDamageBonusMaxLevel * ModConfig.get().tools.combat.earlyDamageBonusPerLevel) + 
                ((effectiveLevel - ModConfig.get().tools.combat.earlyDamageBonusMaxLevel) * ModConfig.get().tools.combat.lateDamageBonusPerLevel);
        }
        return ModConfig.get().tools.combat.baseDamageMultiplier + xpMultiplier;
    }

    public static float applyDamageBonus(Player player, float damage) {
        if (damage <= 0.0F) {
            return damage;
        }
        return damage * calculateMultiplier(player.experienceLevel) * ModConfig.get().tools.combat.globalDamageMultiplier;
    }
}
