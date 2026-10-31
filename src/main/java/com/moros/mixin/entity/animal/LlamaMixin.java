package com.moros.mixin.entity.animal;

import com.moros.animal.ai.GoalHandler;
import com.moros.animal.ai.goal.HorseFearPlayerGoal;
import com.moros.animal.ai.goal.sensor.AnimalThreatSensorGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.horse.Llama;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Llama.class)
public abstract class LlamaMixin {
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Llama mob = (Llama) (Object) this;
        if (mob.isTraderLlama()) {
            GoalHandler.addGoal(mob, new TemptGoal(mob, 1.25D, mob::isFood, false), 2);
            return;
        }
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new HorseFearPlayerGoal(mob, sensor), 1);
        GoalHandler.changeGoalPriority(mob, RunAroundLikeCrazyGoal.class, 1);
        GoalHandler.removeGoal(mob, goal -> goal instanceof TemptGoal);
        GoalHandler.addGoal(mob, new TemptGoal(mob, 1.25D, mob::isFood, false), 5);
    }
}
