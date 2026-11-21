package com.moros.mixin.entity.ai;

import com.moros.feature.entity.animal.fear.FearHandler;
import net.minecraft.world.entity.ai.goal.BegGoal;
import net.minecraft.world.entity.animal.Wolf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BegGoal.class)
public abstract class BegGoalMixin {
    @Shadow @Final
    private Wolf wolf;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void matamoros$canUse(CallbackInfoReturnable<Boolean> cir) {
        if (FearHandler.isAfraid(this.wolf)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true)
    private void matamoros$canContinueToUse(CallbackInfoReturnable<Boolean> cir) {
        if (FearHandler.isAfraid(this.wolf)) {
            cir.setReturnValue(false);
        }
    }
}
