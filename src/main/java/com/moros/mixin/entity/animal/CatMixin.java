package com.moros.mixin.entity.animal;

import com.moros.core.entity.ai.GoalHelper;
import com.moros.feature.animal.fear.behaviour.AnimalFearPlayerGoal;
import com.moros.feature.animal.fear.sensor.AnimalThreatSensorGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Cat.class)
public abstract class CatMixin extends TamableAnimal {
    protected CatMixin(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Cat mob = (Cat) (Object) this;
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.changeGoalPriority(mob, FloatGoal.class, 0);
        GoalHelper.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 1);
        GoalHelper.changeGoalPriority(mob, PanicGoal.class, 1);
        GoalHelper.removeGoal(mob, goal -> goal instanceof TemptGoal);
        GoalHelper.addGoal(mob, new TemptGoal(mob, 0.8D, mob::isFood, false), 4);
    }

    @Inject(method = "reassessTameGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$reassessTameGoals(CallbackInfo ci) {
        ci.cancel();
    }
}
