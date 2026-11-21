package com.moros.feature.equipment.combat;

import com.moros.config.ModConfig;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
        AttributeInstance attribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attribute == null) {
            return damage;
        }
        float bonus = (float) (attribute.getBaseValue() * (calculateMultiplier(player.experienceLevel) - 1.0F));
        return Math.max(0.0F, damage + bonus) * ModConfig.get().tools.combat.globalDamageMultiplier;
    }
}
