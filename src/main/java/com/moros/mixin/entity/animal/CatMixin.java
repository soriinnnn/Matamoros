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
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.CatLieOnBedGoal;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Cat.class)
public abstract class CatMixin extends TamableAnimal {
    protected CatMixin(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Cat mob = (Cat) (Object) this;

        GoalHandler.removeGoal(mob, goal ->
            goal instanceof FloatGoal ||
            goal instanceof PanicGoal ||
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
        GoalHandler.changeGoalPriority(mob, SitWhenOrderedToGoal.class, 4);
        GoalHandler.changeGoalPriority(mob, goal -> goal.getClass().getSimpleName().equals("CatRelaxOnOwnerGoal"), 5);
        GoalHandler.addGoal(mob, new AnimalBreedGoal(mob, 0.8D), 6);
        GoalHandler.addGoal(mob, new AnimalTemptGoal(mob, 0.8D, mob::isFood), 7);
        GoalHandler.changeGoalPriority(mob, CatLieOnBedGoal.class, 8);
        GoalHandler.changeGoalPriority(mob, FollowOwnerGoal.class, 9);
        GoalHandler.changeGoalPriority(mob, CatSitOnBlockGoal.class, 10);
        GoalHandler.changeGoalPriority(mob, LeapAtTargetGoal.class, 11);
        GoalHandler.changeGoalPriority(mob, OcelotAttackGoal.class, 12);
        GoalHandler.addGoal(mob, new AnimalRandomStrollGoal(mob, 0.8D), 13);
        GoalHandler.addGoal(mob, new AnimalLookAtGoal(mob, Player.class, 10.0F), 14);
        GoalHandler.addGoal(mob, new AnimalRandomLookAroundGoal(mob), 15);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Cat mob = (Cat) (Object) this;
        InteractionResult result = TamingHandler.handleAnimalInteract(mob, player, hand);
        if (result != null) {
            cir.setReturnValue(result);
            return;
        }
        if (!TamingHandler.isTamed(mob)) {
            cir.setReturnValue(InteractionResult.sidedSuccess(player.level().isClientSide()));
        }
    }

    @Inject(method = "reassessTameGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$reassessTameGoals(CallbackInfo ci) {
        ci.cancel();
    }
}
