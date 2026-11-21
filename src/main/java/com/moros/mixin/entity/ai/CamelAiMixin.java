package com.moros.mixin.entity.ai;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.ai.behaviour.CamelFearPlayerBehaviour;
import com.moros.feature.entity.animal.ai.behaviour.sensor.AnimalThreatSensor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.camel.CamelAi;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CamelAi.class)
public abstract class CamelAiMixin {
    @Final @Mutable @Shadow
    private static ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    @Final @Mutable @Shadow
    private static ImmutableList<SensorType<? extends Sensor<? super Camel>>> SENSOR_TYPES;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void matamoros$clinit(CallbackInfo ci) {
        MEMORY_TYPES = ImmutableList.<MemoryModuleType<?>>builder().addAll(MEMORY_TYPES).add(MemoryModuleType.AVOID_TARGET).build();
        SENSOR_TYPES = ImmutableList.<SensorType<? extends Sensor<? super Camel>>>builder().addAll(SENSOR_TYPES).add(new SensorType<>(AnimalThreatSensor::new)).build();
    }

    @Inject(method = "makeBrain", at = @At("RETURN"))
    private static void matamoros$makeBrain(Brain<Camel> brain, CallbackInfoReturnable<Brain<?>> cir) {
        brain.addActivityWithConditions(Activity.AVOID, ImmutableList.of(Pair.of(0, new CamelFearPlayerBehaviour())), ImmutableSet.of(Pair.of(MemoryModuleType.AVOID_TARGET, MemoryStatus.VALUE_PRESENT)));
    }

    @Inject(method = "updateActivity", at = @At("HEAD"), cancellable = true)
    private static void matamoros$updateActivity(Camel camel, CallbackInfo ci) {
        camel.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.AVOID, Activity.IDLE));
        ci.cancel();
    }

    @Redirect(method = "initCoreActivity", at = @At(value = "NEW", target = "net/minecraft/world/entity/animal/camel/CamelAi$CamelPanic"))
    private static CamelAi.CamelPanic matamoros$initCoreActivity$CamelPanic(float speedMultiplier) {
        return new CamelAi.CamelPanic(speedMultiplier) {
            @Override
            protected boolean checkExtraStartConditions(ServerLevel serverLevel, Camel mob) {
                return !FearHandler.isAfraid(mob) && super.checkExtraStartConditions(serverLevel, mob);
            }

            @Override
            protected boolean canStillUse(ServerLevel serverLevel, Camel mob, long gameTime) {
                return !FearHandler.isAfraid(mob) && super.canStillUse(serverLevel, mob, gameTime);
            }
        };
    }

    @Redirect(method = "initIdleActivity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/BabyFollowAdult;create(Lnet/minecraft/util/valueproviders/UniformInt;F)Lnet/minecraft/world/entity/ai/behavior/OneShot;"))
    private static OneShot<AgeableMob> matamoros$initIdleActivity$BabyFollowAdult(UniformInt followRange, float defaultSpeed) {
        OneShot<AgeableMob> followBehavior = BabyFollowAdult.create(followRange, mob -> {
            if (!(mob instanceof Camel camel)) {
                return defaultSpeed;
            }
            AgeableMob adult = camel.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT).orElse(null);
            if (FearHandler.isAfraid(adult)) {
                return FearHandler.getFleeSpeed(adult);
            }
            return defaultSpeed;
        });
        return BehaviorBuilder.triggerIf(mob -> !FearHandler.isAfraid(mob), followBehavior);
    }
}
