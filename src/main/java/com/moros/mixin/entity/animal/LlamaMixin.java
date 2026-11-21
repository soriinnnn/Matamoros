package com.moros.mixin.entity.animal;

import com.moros.feature.entity.animal.ai.GoalHandler;
import com.moros.feature.entity.animal.ai.goal.AnimalBreedGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalFollowParentGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalLookAtGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalPanicGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomLookAroundGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomStrollGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalSwimGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalTemptGoal;
import com.moros.feature.entity.animal.ai.goal.HorseFearPlayerGoal;
import com.moros.feature.entity.animal.ai.goal.sensor.AnimalPanicSensorGoal;
import com.moros.feature.entity.animal.fear.ThreatSensorGoal;
import com.moros.feature.entity.animal.fear.FearHandler;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Llama.class)
public abstract class LlamaMixin {
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Llama mob = (Llama) (Object) this;

        GoalHandler.removeGoal(mob, goal -> 
            goal instanceof FloatGoal ||
            goal instanceof PanicGoal ||
            goal instanceof BreedGoal ||
            goal instanceof TemptGoal ||
            goal instanceof FollowParentGoal ||
            goal instanceof WaterAvoidingRandomStrollGoal ||
            goal instanceof LookAtPlayerGoal ||
            goal instanceof RandomLookAroundGoal
        );
        
        if (!mob.isTraderLlama()) {
            ThreatSensorGoal sensor = new ThreatSensorGoal(mob);
            GoalHandler.addGoal(mob, sensor, 0);
            GoalHandler.addGoal(mob, new HorseFearPlayerGoal(mob, sensor), 2);
        }
        GoalHandler.addGoal(mob, new AnimalPanicSensorGoal(mob), 0);
        
        GoalHandler.addGoal(mob, new AnimalSwimGoal(mob), 1);
        GoalHandler.changeGoalPriority(mob, RunAroundLikeCrazyGoal.class, 3);
        GoalHandler.changeGoalPriority(mob, LlamaFollowCaravanGoal.class, 4);
        GoalHandler.changeGoalPriority(mob, RangedAttackGoal.class, 5);
        GoalHandler.addGoal(mob, new AnimalPanicGoal(mob, FearHandler.getFleeSpeed(mob)), 6);
        GoalHandler.addGoal(mob, new AnimalBreedGoal(mob, 1.0D), 7);
        GoalHandler.addGoal(mob, new AnimalTemptGoal(mob, 1.25D, mob::isFood), 8);
        GoalHandler.addGoal(mob, new AnimalFollowParentGoal(mob, 1.0D), 9);
        GoalHandler.addGoal(mob, new AnimalRandomStrollGoal(mob, 0.7D), 10);
        GoalHandler.addGoal(mob, new AnimalLookAtGoal(mob, Player.class, 6.0F), 11);
        GoalHandler.addGoal(mob, new AnimalRandomLookAroundGoal(mob), 12);
    }
}
