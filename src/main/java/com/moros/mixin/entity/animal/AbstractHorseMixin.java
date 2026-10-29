package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.GoalHelper;
import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.FearHelper;
import com.moros.core.entity.fear.behaviour.HorseFearPlayerGoal;
import com.moros.core.entity.fear.sensor.AnimalThreatSensorGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Mule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin implements FearAccess {
    @Override
    public float matamoros$getFleeSpeedModifier() {
        return ModConfig.get().fear.horse.fleeSpeedModifier;
    }

    @Override
    public float matamoros$getDetectionDistance() {
        return ModConfig.get().fear.horse.detectionDistance;
    }

    @Override
    public float matamoros$getSneakDetectionDistance() {
        return ModConfig.get().fear.horse.sneakDetectionDistance;
    }

    @Inject(method = "canEatGrass", at = @At("HEAD"), cancellable = true)
    private void matamoros$canEatGrass(CallbackInfoReturnable<Boolean> cir) {
        AbstractHorse mob = (AbstractHorse) (Object) this;
        if (FearHelper.isAfraid(mob)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        AbstractHorse mob = (AbstractHorse) (Object) this;
        if (!(mob instanceof Horse) && !(mob instanceof Donkey) && !(mob instanceof Mule)) {
            return;
        }
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.addGoal(mob, new HorseFearPlayerGoal(mob, sensor), 1);
        GoalHelper.changeGoalPriority(mob, PanicGoal.class, 1);
        GoalHelper.addGoal(mob, new TemptGoal(mob, 1.25D, mob::isFood, false), 3);
    }
}
