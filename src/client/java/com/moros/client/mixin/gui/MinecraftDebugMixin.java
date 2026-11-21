package com.moros.client.mixin.gui;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftDebugMixin {
    @Inject(method = "showOnlyReducedInfo", at = @At("HEAD"), cancellable = true)
    private void matamoros$showOnlyReducedInfo$forceReduced(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
