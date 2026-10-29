package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.GoalHelper;
import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.behaviour.AnimalFearPlayerGoal;
import com.moros.core.entity.fear.sensor.AnimalThreatSensorGoal;
import com.moros.core.entity.tame.TameHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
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
public abstract class OcelotMixin extends Animal implements FearAccess {
    protected OcelotMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void matamoros$createAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue()
            .add(Attributes.MAX_HEALTH, ModConfig.get().animals.stats.ocelotHealth)
            .add(Attributes.MOVEMENT_SPEED, ModConfig.get().animals.stats.ocelotMovementSpeed));
    }

    @Override
    public float matamoros$getDetectionDistance() {
        return ModConfig.get().fear.ocelot.detectionDistance;
    }

    @Override
    public float matamoros$getSneakDetectionDistance() {
        return ModConfig.get().fear.ocelot.sneakDetectionDistance;
    }

    @Override
    public float matamoros$getFleeSpeedModifier() {
        return ModConfig.get().fear.ocelot.fleeSpeedModifier;
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Ocelot mob = (Ocelot) (Object) this;
        if (TameHelper.shouldPassToOffhand(mob, player, hand)) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }
        InteractionResult tameResult = TameHelper.tryTame(mob, player, hand);
        if (tameResult.consumesAction()) {
            cir.setReturnValue(tameResult);
        }
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Ocelot mob = (Ocelot) (Object) this;
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.changeGoalPriority(mob, FloatGoal.class, 0);
        GoalHelper.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 1);
        GoalHelper.addGoal(mob, new PanicGoal(mob, 1.5D), 1);
        GoalHelper.removeGoal(mob, goal -> goal instanceof TemptGoal);
        GoalHelper.addGoal(mob, new TemptGoal(mob, 0.8D, mob::isFood, false), 3);
    }

    @Inject(method = "reassessTrustingGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$reassessTrustingGoals(CallbackInfo ci) {
        ci.cancel();
    }
}
