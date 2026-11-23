package com.moros.mixin.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.config.ModConfig;
import com.moros.config.WeatherConfig;
import com.moros.feature.farming.beehive.BeehiveCatchUpHandler;
import com.moros.feature.farming.crop.crop.CropCatchUpHandler;
import com.moros.feature.workstation.brewing.BrewingCatchUpHandler;
import com.moros.feature.workstation.furnace.FurnaceCatchUpHandler;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.chunk.ChunkTimeTracker;
import com.moros.feature.world.copper.CopperCatchUpHandler;
import com.moros.feature.world.moon.MoonPhaseType;
import com.moros.feature.world.moon.MoonSavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Shadow @Final
    private static IntProvider THUNDER_DELAY;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setDayTime(J)V"))
    private void matamoros$tick$wrapSleepWakeTime(ServerLevel level, long dayTime, Operation<Void> original) {
        if (ModConfig.get().player.sleep.wakeUpTime <= 0 || ModConfig.get().player.sleep.wakeUpTime >= 24000) {
            original.call(level, dayTime);
            return;
        }
        long targetTime = dayTime - 24000L + ModConfig.get().player.sleep.wakeUpTime;
        original.call(level, targetTime);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;resetWeatherCycle()V"))
    private void matamoros$tick$wrapResetWeather(ServerLevel level, Operation<Void> original) {
        if (ModConfig.get().player.sleep.preservesWeather) {
            return;
        }
        original.call(level);
    }

    @WrapOperation(method = "advanceWeatherCycle", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/valueproviders/IntProvider;sample(Lnet/minecraft/util/RandomSource;)I"))
    private int matamoros$advanceWeatherCycle$wrapWeatherDuration(IntProvider provider, RandomSource random, Operation<Integer> original) {
        WeatherConfig config = ModConfig.get().weather;
        if (provider == ServerLevel.RAIN_DELAY) {
            return random.nextIntBetweenInclusive(config.minClearTime, config.maxClearTime);
        }
        if (provider == ServerLevel.RAIN_DURATION) {
            return random.nextIntBetweenInclusive(config.minRainTime, config.maxRainTime);
        }
        if (provider == THUNDER_DELAY) {
            return random.nextIntBetweenInclusive(config.minClearThunderTime, config.maxClearThunderTime);
        }
        if (provider == ServerLevel.THUNDER_DURATION) {
            return random.nextIntBetweenInclusive(config.minThunderTime, config.maxThunderTime);
        }
        return original.call(provider, random);
    }

    @ModifyVariable(method = "tickChunk", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int matamoros$tickChunk$modifyRandomTickSpeed(int randomTickSpeed) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (level.dimension() != Level.OVERWORLD || randomTickSpeed <= 0) {
            return randomTickSpeed;
        }
        MoonPhaseType phase = MoonSavedData.get(level).getCurrentPhase();
        if (phase == MoonPhaseType.HARVEST_MOON) {
            return randomTickSpeed + ModConfig.get().moon.harvest.randomTickBonus;
        }
        if (phase == MoonPhaseType.HALO_MOON) {
            return randomTickSpeed + ModConfig.get().moon.halo.randomTickBonus;
        }
        if (phase == MoonPhaseType.BLUE_MOON && TimeHelper.getDay(level.getDayTime()) > 0) {
            return randomTickSpeed + ModConfig.get().moon.blue.randomTickBonus;
        }
        return randomTickSpeed;
    }

    @Inject(method = "tickChunk", at = @At("HEAD"))
    private void matamoros$tickChunk(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        CropCatchUpHandler.onChunkTick(level, chunk);
        FurnaceCatchUpHandler.onChunkTick(level, chunk);
        BrewingCatchUpHandler.onChunkTick(level, chunk);
        BeehiveCatchUpHandler.onChunkTick(level, chunk);
        CopperCatchUpHandler.onChunkTick(level, chunk);
        ((ChunkTimeTracker) chunk).matamoros$setLastTickTime(level.getGameTime());
    }
}
