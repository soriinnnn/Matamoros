package com.moros.player.survival;

import com.moros.config.ModConfig;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class PlayerEnvironmentHandler {
    private PlayerEnvironmentHandler() {}

    public static void tick(ServerPlayer player) {
        if (player == null) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            removeEffect(player, MobEffects.DIG_SLOWDOWN);
            return;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        updateRainExposure(player);
        if (player.serverLevel().isRainingAt(player.blockPosition()) && ModConfig.get().player.environment.rainExhaustionDrain > 0.0F) {
            player.causeFoodExhaustion(ModConfig.get().player.environment.rainExhaustionDrain);
        }
    }

    public static void updateRainExposure(ServerPlayer player) {
        if (player == null || player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean isRaining = player.serverLevel().isRainingAt(player.blockPosition());
        if (!isRaining) {
            removeEffect(player, MobEffects.DIG_SLOWDOWN);
            return;
        }
        if (ModConfig.get().player.environment.rainMiningFatigue) {
            addEffect(player, MobEffects.DIG_SLOWDOWN);
        }
    }
    
    private static void addEffect(ServerPlayer player, Holder<MobEffect> effect) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null) {
            player.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
        }
    }
    
    private static void removeEffect(ServerPlayer player, Holder<MobEffect> effect) {
        MobEffectInstance current = player.getEffect(effect);
        if (current != null && current.isInfiniteDuration()) {
            player.removeEffect(effect);
        }
    }
}
