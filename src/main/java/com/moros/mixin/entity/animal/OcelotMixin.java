package com.moros.mixin.entity.animal;

import com.moros.animal.ai.GoalHandler;
import com.moros.animal.ai.behaviour.AnimalFearPlayerGoal;
import com.moros.animal.ai.sensor.AnimalThreatSensorGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Ocelot.class)
public abstract class OcelotMixin extends Animal {
    protected OcelotMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Ocelot mob = (Ocelot) (Object) this;
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.changeGoalPriority(mob, FloatGoal.class, 0);
        GoalHandler.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 1);
        GoalHandler.addGoal(mob, new PanicGoal(mob, 1.5D), 1);
        GoalHandler.removeGoal(mob, goal -> goal instanceof TemptGoal);
        GoalHandler.addGoal(mob, new TemptGoal(mob, 0.8D, mob::isFood, false), 3);
    }

    @Inject(method = "reassessTrustingGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$reassessTrustingGoals(CallbackInfo ci) {
        ci.cancel();
    }
}
