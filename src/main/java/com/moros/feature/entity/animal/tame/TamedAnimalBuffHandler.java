package com.moros.feature.entity.animal.tame;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

public final class TamedAnimalBuffHandler {
    private static final int CHECK_INTERVAL_TICKS = 20;

    private TamedAnimalBuffHandler() {}

    public static void tick(Animal animal) {
        if (animal.level().isClientSide() || (animal.tickCount % CHECK_INTERVAL_TICKS != 0)) {
            return;
        }
        if (isTamed(animal)) {
            applyBuffs(animal);
        }
    }

    public static boolean isTamed(LivingEntity entity) {
        if (entity instanceof TamableAnimal tamable && tamable.isTame()) {
            return true;
        }
        if (entity instanceof AbstractHorse horse && horse.isTamed()) {
            return true;
        }
        return false;
    }

    public static void applyBuffs(LivingEntity entity) {
        if (!entity.hasEffect(MobEffects.REGENERATION)) {
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
        }
        if (!entity.hasEffect(MobEffects.DAMAGE_RESISTANCE)) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
        }
    }
}
