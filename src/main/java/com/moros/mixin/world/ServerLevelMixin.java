package com.moros.mixin.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.config.ModConfig;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setDayTime(J)V"))
    private void matamoros$wrapSleepWakeTime(ServerLevel level, long dayTime, Operation<Void> original) {
        if (ModConfig.get().player.sleep.wakeUpTime <= 0 || ModConfig.get().player.sleep.wakeUpTime >= 24000) {
            original.call(level, dayTime);
            return;
        }
        long targetTime = dayTime - 24000L + ModConfig.get().player.sleep.wakeUpTime;
        original.call(level, targetTime);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;resetWeatherCycle()V"))
    private void matamoros$wrapResetWeather(ServerLevel level, Operation<Void> original) {
        if (ModConfig.get().player.sleep.preservesWeather) {
            return;
        }
        original.call(level);
    }
}
