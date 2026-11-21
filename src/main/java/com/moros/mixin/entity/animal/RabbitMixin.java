package com.moros.mixin.entity.animal;

import com.moros.feature.entity.animal.ai.GoalHandler;
import com.moros.feature.entity.animal.ai.goal.RabbitFearPlayerGoal;
import com.moros.feature.entity.animal.ai.goal.sensor.RabbitThreatSensorGoal;
import com.moros.mixin.entity.ai.AvoidEntityGoalAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Rabbit.class)
public abstract class RabbitMixin extends Animal {
    protected RabbitMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Rabbit mob = (Rabbit) (Object) this;
        RabbitThreatSensorGoal sensor = new RabbitThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.changeGoalPriority(mob, FloatGoal.class, 0);
        GoalHandler.addGoal(mob, new RabbitFearPlayerGoal(mob, sensor), 1);
        GoalHandler.changeGoalPriority(mob, ClimbOnTopOfPowderSnowGoal.class, 1);
        GoalHandler.changeGoalPriority(mob, PanicGoal.class, 1);
        GoalHandler.removeGoal(mob, goal -> goal instanceof AvoidEntityGoal<?> avoid && ((AvoidEntityGoalAccessor) avoid).matamoros$getAvoidClass() == Player.class);
    }
}
