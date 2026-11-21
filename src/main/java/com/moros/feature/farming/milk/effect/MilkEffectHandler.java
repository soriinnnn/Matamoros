package com.moros.feature.farming.milk.effect;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

public final class MilkEffectHandler {
    private MilkEffectHandler() {}

    public static void cleanseEffects(LivingEntity entity) {
        if (entity != null) {
            entity.removeAllEffects();
        }
    }

    public static boolean removeLastEffect(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (entity instanceof EffectOrderAccess access) {
            Holder<MobEffect> lastEffect = access.matamoros$getLastEffect();
            if (lastEffect != null) {
                return entity.removeEffect(lastEffect);
            }
        }
        return false;
    }
}
