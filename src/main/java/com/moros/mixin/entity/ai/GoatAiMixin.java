package com.moros.mixin.entity.ai;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.moros.feature.entity.animal.diet.EatBlockBehaviour;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.ai.behaviour.GoatFearPlayerBehaviour;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.goat.GoatAi;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GoatAi.class)
public abstract class GoatAiMixin {
    @Inject(method = "makeBrain", at = @At("RETURN"))
    private static void matamoros$makeBrain(Brain<Goat> brain, CallbackInfoReturnable<Brain<?>> cir) {
        brain.addActivityWithConditions(Activity.AVOID, ImmutableList.of(Pair.of(0, new GoatFearPlayerBehaviour())), ImmutableSet.of(Pair.of(MemoryModuleType.AVOID_TARGET, MemoryStatus.VALUE_PRESENT)));
    }

    @Inject(method = "initIdleActivity", at = @At("TAIL"))
    private static void matamoros$addEatBlockToIdleActivity(Brain<Goat> brain, CallbackInfo ci) {
        brain.addActivity(Activity.IDLE, ImmutableList.of(Pair.of(3, new EatBlockBehaviour())));
    }

    @Inject(method = "updateActivity", at = @At("HEAD"), cancellable = true)
    private static void matamoros$updateActivity(Goat goat, CallbackInfo ci) {
        goat.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.AVOID, Activity.RAM, Activity.LONG_JUMP, Activity.IDLE));
        ci.cancel();
    }

    @Redirect(method = "initCoreActivity", at = @At(value = "NEW", target = "net/minecraft/world/entity/ai/behavior/AnimalPanic"))
    private static AnimalPanic<PathfinderMob> matamoros$initCoreActivity$AnimalPanic(float speedMultiplier) {
        return new AnimalPanic<>(speedMultiplier) {
            @Override
            protected boolean checkExtraStartConditions(ServerLevel serverLevel, PathfinderMob mob) {
                return !FearHandler.isAfraid(mob) && super.checkExtraStartConditions(serverLevel, mob);
            }

            @Override
            protected boolean canStillUse(ServerLevel serverLevel, PathfinderMob mob, long gameTime) {
                return !FearHandler.isAfraid(mob) && super.canStillUse(serverLevel, mob, gameTime);
            }
        };
    }

    @Redirect(method = "initIdleActivity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/behavior/BabyFollowAdult;create(Lnet/minecraft/util/valueproviders/UniformInt;F)Lnet/minecraft/world/entity/ai/behavior/OneShot;"))
    private static OneShot<AgeableMob> matamoros$initIdleActivity(UniformInt followRange, float defaultSpeed) {
        OneShot<AgeableMob> followBehavior = BabyFollowAdult.create(followRange, mob -> {
            if (!(mob instanceof Goat goat)) {
                return defaultSpeed;
            }
            AgeableMob adult = goat.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT).orElse(null);
            if (FearHandler.isAfraid(adult)) {
                return FearHandler.getFleeSpeed(adult);
            }
            return defaultSpeed;
        });
        return BehaviorBuilder.triggerIf(mob -> !FearHandler.isAfraid(mob), followBehavior);
    }
}
