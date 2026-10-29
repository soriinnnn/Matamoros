package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.GoalHelper;
import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.FearType;
import com.moros.core.entity.fear.behaviour.AnimalFearPlayerGoal;
import com.moros.core.entity.fear.sensor.AnimalThreatSensorGoal;
import com.moros.core.entity.tame.TameHelper;
import java.util.Set;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sheep.class)
public abstract class SheepMixin implements FearAccess {
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult result = TameHelper.tryTame((Sheep) (Object) this, player, hand);
        if (result.consumesAction()) {
            cir.setReturnValue(result);
        }
    }

    @Override
    public Set<FearType> matamoros$getFears() {
        return PREY_FEARS;
    }

    @Override
    public float matamoros$getDetectionDistance() {
        return ModConfig.get().fear.sheep.detectionDistance;
    }

    @Override
    public float matamoros$getSneakDetectionDistance() {
        return ModConfig.get().fear.sheep.sneakDetectionDistance;
    }

    @Override
    public float matamoros$getFleeSpeedModifier() {
        return ModConfig.get().fear.sheep.fleeSpeedModifier;
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Sheep mob = (Sheep) (Object) this;
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 1);
        GoalHelper.changeGoalPriority(mob, PanicGoal.class, 1);
    }
}
