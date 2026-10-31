package com.moros.mixin.entity.animal;

import com.moros.animal.ai.GoalHandler;
import com.moros.animal.fear.FearHandler;
import com.moros.animal.ai.goal.HorseFearPlayerGoal;
import com.moros.animal.ai.goal.sensor.AnimalThreatSensorGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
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
public abstract class AbstractHorseMixin {
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        AbstractHorse mob = (AbstractHorse) (Object) this;
        if (!(mob instanceof Horse) && !(mob instanceof Donkey) && !(mob instanceof Mule)) {
            return;
        }
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new HorseFearPlayerGoal(mob, sensor), 1);
        GoalHandler.changeGoalPriority(mob, PanicGoal.class, 1);
        GoalHandler.changeGoalPriority(mob, RunAroundLikeCrazyGoal.class, 1);
        GoalHandler.addGoal(mob, new TemptGoal(mob, 1.25D, mob::isFood, false), 3);
    }

    @Inject(method = "canEatGrass", at = @At("HEAD"), cancellable = true)
    private void matamoros$canEatGrass(CallbackInfoReturnable<Boolean> cir) {
        AbstractHorse mob = (AbstractHorse) (Object) this;
        if (FearHandler.isAfraid(mob)) {
            cir.setReturnValue(false);
        }
    }
}
