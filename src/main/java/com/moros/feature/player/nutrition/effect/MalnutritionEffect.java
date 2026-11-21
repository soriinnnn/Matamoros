package com.moros.feature.player.nutrition.effect;

import com.moros.config.ModConfig;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class MalnutritionEffect extends MobEffect {
    public MalnutritionEffect() {
        super(MobEffectCategory.HARMFUL, 0x587A33);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        if (player.level().isClientSide()) {
            return true;
        }
        float exhaustion = player.isSprinting() ? ModConfig.get().player.nutrition.malnutrition.sprintExhaustion : ModConfig.get().player.nutrition.malnutrition.baseExhaustion;
        player.causeFoodExhaustion(exhaustion * (amplifier + 1));
        return true;
    }
}
