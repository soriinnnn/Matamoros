package com.moros.client.mixin.patchouli;

import net.minecraft.world.InteractionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.handler.BookRightClickHandler")
public class BookRightClickHandlerMixin {
    @Inject(method = "onRenderHUD", at = @At("HEAD"), cancellable = true)
    private static void matamoros$onRenderHUD$disableHudLookup(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "onRightClick", at = @At("HEAD"), cancellable = true)
    private static void matamoros$onRightClick$disableShiftClick(CallbackInfoReturnable<InteractionResult> cir) {
        cir.setReturnValue(InteractionResult.PASS);
    }
}
