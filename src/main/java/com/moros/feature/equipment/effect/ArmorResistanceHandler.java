package com.moros.feature.equipment.effect;

import com.moros.config.ModConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ArmorResistanceHandler {
    private ArmorResistanceHandler() {}

    public static void updateResistance(LivingEntity entity) {
        double armor = entity.getAttributeValue(Attributes.ARMOR);
        if (armor > ModConfig.get().equipment.resistance.threshold) {
            addEffect(entity, MobEffects.DAMAGE_RESISTANCE);
        } 
        else {
            removeEffect(entity, MobEffects.DAMAGE_RESISTANCE);
        }
    }

    private static void addEffect(LivingEntity entity, Holder<MobEffect> effect) {
        MobEffectInstance current = entity.getEffect(effect);
        if (current == null) {
            entity.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
        }
    }

    private static void removeEffect(LivingEntity entity, Holder<MobEffect> effect) {
        MobEffectInstance current = entity.getEffect(effect);
        if (current != null && current.isInfiniteDuration()) {
            entity.removeEffect(effect);
        }
    }
}
