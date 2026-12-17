package com.moros.mixin.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NonTameRandomTargetGoal.class)
public abstract class NonTameRandomTargetGoalMixin extends TargetGoal {
    @Shadow @Final
    private TamableAnimal tamableMob;

    protected NonTameRandomTargetGoalMixin(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true)
    private void matamoros$canContinueToUse(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(!this.tamableMob.isTame() && super.canContinueToUse());
    }
}
