package com.moros.client.mixin.patchouli;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.text.TextLayouter")
public class TextLayouterMixin {
    @Inject(method = "adjustScale", at = @At("HEAD"), cancellable = true)
    private void matamoros$adjustScale$disableDynamicResize(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
