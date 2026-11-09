package com.moros.player.nutrition.effect;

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
        if (!(entity instanceof Player player) || player.level().isClientSide()) {
            return false;
        }
        if (player.isPassenger()) {
            return true;
        }
        float exhaustion = isActive(player) ? ModConfig.get().player.nutrition.malnutrition.sprintExhaustion : ModConfig.get().player.nutrition.malnutrition.baseExhaustion;
        player.causeFoodExhaustion(exhaustion * (amplifier + 1));
        return true;
    }
    
    private static boolean isActive(Player player) {
        double dx = player.getX() - player.xo;
        double dz = player.getZ() - player.zo;
        boolean moving = !player.isPassenger() && dx * dx + dz * dz > 1.0E-6;
        return player.isFallFlying() ||player.isSprinting() || player.isSwimming() || moving;
    }
}
