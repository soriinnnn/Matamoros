package com.moros.mixin.entity.animal;

import com.moros.feature.entity.animal.ai.GoalHandler;
import com.moros.feature.entity.animal.ai.goal.AnimalBreedGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalFearPlayerGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalLookAtGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalPanicGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomLookAroundGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomStrollGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalSwimGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalTemptGoal;
import com.moros.feature.entity.animal.ai.goal.sensor.AnimalPanicSensorGoal;
import com.moros.feature.entity.animal.fear.ThreatSensorGoal;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.tame.TamingHandler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Ocelot.class)
public abstract class OcelotMixin extends Animal {
    protected OcelotMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Ocelot mob = (Ocelot) (Object) this;

        GoalHandler.removeGoal(mob, goal ->
            goal instanceof FloatGoal ||
            goal instanceof BreedGoal ||
            goal instanceof TemptGoal ||
            goal instanceof WaterAvoidingRandomStrollGoal ||
            goal instanceof LookAtPlayerGoal
        );
        
        ThreatSensorGoal sensor = new ThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new AnimalPanicSensorGoal(mob), 0);

        GoalHandler.addGoal(mob, new AnimalSwimGoal(mob), 1);
        GoalHandler.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 2);
        GoalHandler.addGoal(mob, new AnimalPanicGoal(mob, FearHandler.getFleeSpeed(mob)), 3);
        GoalHandler.addGoal(mob, new AnimalBreedGoal(mob, 0.8D), 4);
        GoalHandler.addGoal(mob, new AnimalTemptGoal(mob, 0.8D, mob::isFood), 5);
        GoalHandler.changeGoalPriority(mob, LeapAtTargetGoal.class, 6);
        GoalHandler.changeGoalPriority(mob, OcelotAttackGoal.class, 7);
        GoalHandler.addGoal(mob, new AnimalRandomStrollGoal(mob, 0.8D), 8);
        GoalHandler.addGoal(mob, new AnimalLookAtGoal(mob, Player.class, 10.0F), 9);
        GoalHandler.addGoal(mob, new AnimalRandomLookAroundGoal(mob), 10);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Ocelot mob = (Ocelot) (Object) this;
        InteractionResult result = TamingHandler.handleAnimalInteract(mob, player, hand);
        if (result != null) {
            cir.setReturnValue(result);
            return;
        }
        if (!TamingHandler.isTamed(mob)) {
            cir.setReturnValue(InteractionResult.sidedSuccess(player.level().isClientSide()));
        }
    }

    @Inject(method = "reassessTrustingGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$reassessTrustingGoals(CallbackInfo ci) {
        ci.cancel();
    }
}
