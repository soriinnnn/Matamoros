package com.moros.feature.player.survival;

import com.moros.config.ModConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class PlayerSleepHandler {
    private PlayerSleepHandler() {}

    public static void handleWakeUp(ServerPlayer player, long timeSlept) {
        if (!ModConfig.get().player.sleep.restorationEnabled || player == null) {
            return;
        }
        if (timeSlept >= ModConfig.get().player.sleep.fullSleepTicks) {
            player.causeFoodExhaustion(9.0F);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        } 
        else if (timeSlept >= ModConfig.get().player.sleep.partialSleepTicks) {
            player.causeFoodExhaustion(5.0F);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
        } 
        else if (timeSlept > 0) {
            player.causeFoodExhaustion(1.0F);
        }
    }
}
