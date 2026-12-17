package com.moros.mixin.entity.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LeapAtTargetGoal.class)
public abstract class LeapAtTargetGoalMixin extends Goal {
    @Shadow @Final
    private Mob mob;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void matamoros$init(Mob mob, float yd, CallbackInfo ci) {
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void matamoros$canUse(CallbackInfoReturnable<Boolean> cir) {
        if (this.mob instanceof TamableAnimal tamable && (tamable.isOrderedToSit() || tamable.isInSittingPose())) {
            cir.setReturnValue(false);
        }
    }
}
