package com.moros.client.mixin.patchouli;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.gui.GuiBook")
public class GuiBookMixin {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void matamoros$keyPressed$disableTab(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (keyCode == GLFW.GLFW_KEY_TAB) {
            cir.setReturnValue(true);
        }
    }
}
