package com.moros.mixin.entity.animal;

import com.moros.core.entity.ai.GoalHelper;
import com.moros.feature.animal.fear.behaviour.HorseFearPlayerGoal;
import com.moros.feature.animal.fear.sensor.AnimalThreatSensorGoal;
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
            GoalHelper.addGoal(mob, new TemptGoal(mob, 1.25D, mob::isFood, false), 2);
            return;
        }
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.addGoal(mob, new HorseFearPlayerGoal(mob, sensor), 1);
        GoalHelper.changeGoalPriority(mob, RunAroundLikeCrazyGoal.class, 1);
        GoalHelper.removeGoal(mob, goal -> goal instanceof TemptGoal);
        GoalHelper.addGoal(mob, new TemptGoal(mob, 1.25D, mob::isFood, false), 5);
    }
}
