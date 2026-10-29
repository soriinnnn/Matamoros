package com.moros.mixin.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LeapAtTargetGoal.class)
public abstract class LeapAtTargetGoalMixin {
    @Shadow @Final
    private Mob mob;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void matamoros$canUse(CallbackInfoReturnable<Boolean> cir) {
        if (this.mob instanceof TamableAnimal tamable && (tamable.isOrderedToSit() || tamable.isInSittingPose())) {
            cir.setReturnValue(false);
        }
    }
}
