package com.moros.equipment.effect;

import com.moros.config.EquipmentConfig;
import com.moros.config.ModConfig;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ArmorResistanceHandler {
    private ArmorResistanceHandler() {}

    public static void updateResistance(LivingEntity entity) {
        EquipmentConfig.ResistanceConfig config = ModConfig.get().equipment.resistance;
        double armor = entity.getAttributeValue(Attributes.ARMOR);

        MobEffectInstance currentEffect = entity.getEffect(MobEffects.DAMAGE_RESISTANCE);
        if (armor > config.threshold) {
            if (currentEffect == null || (currentEffect.getAmplifier() == 0 && !currentEffect.isInfiniteDuration())) {
                entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false, config.showIcon));
            }
        } 
        else {
            if (currentEffect != null && currentEffect.getAmplifier() == 0 && currentEffect.isInfiniteDuration()) {
                entity.removeEffect(MobEffects.DAMAGE_RESISTANCE);
            }
        }
    }
}
