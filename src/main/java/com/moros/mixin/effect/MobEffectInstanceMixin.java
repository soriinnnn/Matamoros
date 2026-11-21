package com.moros.mixin.effect;

import com.moros.foundation.tag.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
public abstract class MobEffectInstanceMixin {
    @Shadow public abstract boolean isInfiniteDuration();
    @Shadow public abstract Holder<MobEffect> getEffect();

    @Inject(method = "showIcon", at = @At("HEAD"), cancellable = true)
    private void matamoros$showIcon(CallbackInfoReturnable<Boolean> cir) {
        if (this.isInfiniteDuration() && !this.getEffect().is(ModTags.Effects.ALWAYS_VISIBLE_EFFECTS)) {
            cir.setReturnValue(false);
        }
    }
}
