package com.moros.mixin.effect;

import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
public abstract class MobEffectInstanceMixin {
    @Shadow public abstract boolean isInfiniteDuration();

    @Inject(method = "showIcon", at = @At("HEAD"), cancellable = true)
    private void matamoros$showIcon(CallbackInfoReturnable<Boolean> cir) {
        if (this.isInfiniteDuration()) {
            cir.setReturnValue(false);
        }
    }
}
