package com.moros.client.mixin.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
    @Inject(method = "renderPingIcon", at = @At("HEAD"), cancellable = true)
    private void matamoros$renderPingIcon(GuiGraphics guiGraphics, int width, int x, int y, PlayerInfo playerInfo, CallbackInfo ci) {
        ci.cancel();
    }

    @ModifyConstant(method = "render", constant = @Constant(intValue = 13))
    private int matamoros$render$pingWidth(int constant) {
        return 1;
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;isEncrypted()Z"))
    private boolean matamoros$render$showPlayerHeads(Connection instance, Operation<Boolean> original) {
        return true;
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
    private void matamoros$render$fixRightBorder(GuiGraphics instance, int x1, int y1, int x2, int y2, int color, Operation<Void> original, @Local(ordinal = 11) int totalWidth) {
        if (color == Integer.MIN_VALUE && (totalWidth & 1) != 0) {
            x2++;
        }
        original.call(instance, x1, y1, x2, y2, color);
    }
}
