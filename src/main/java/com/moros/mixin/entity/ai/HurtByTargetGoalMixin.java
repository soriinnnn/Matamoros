package com.moros.mixin.entity.ai;

import com.moros.core.entity.tame.TameHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HurtByTargetGoal.class)
public abstract class HurtByTargetGoalMixin extends TargetGoal {
    protected HurtByTargetGoalMixin(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void matamoros$canUse(CallbackInfoReturnable<Boolean> cir) {
        if (this.mob instanceof Wolf && TameHelper.isTamed(this.mob) && this.mob.getLastHurtByMob() instanceof Player) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "alertOther", at = @At("HEAD"), cancellable = true)
    private void matamoros$alertOther(Mob other, LivingEntity target, CallbackInfo ci) {
        if (other instanceof Wolf && TameHelper.isTamed(other)) {
            ci.cancel();
        }
    }
}
