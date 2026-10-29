package com.moros.client.mixin.recipebook;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookComponentMixin {
    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
    private void matamoros$isVisible(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "updateScreenPosition", at = @At("HEAD"), cancellable = true)
    private void matamoros$updateScreenPosition(int width, int imageWidth, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue((width - imageWidth) / 2);
    }
}
