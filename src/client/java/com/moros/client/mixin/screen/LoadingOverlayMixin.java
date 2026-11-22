package com.moros.client.mixin.screen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.client.feature.screen.MatamorosLogoTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
    @Shadow @Final static ResourceLocation MOJANG_STUDIOS_LOGO_LOCATION;

    @Inject(method = "registerTextures", at = @At("HEAD"), cancellable = true)
    private static void matamoros$registerTextures(Minecraft minecraft, CallbackInfo ci) {
        minecraft.getTextureManager().register(MOJANG_STUDIOS_LOGO_LOCATION, new MatamorosLogoTexture(MOJANG_STUDIOS_LOGO_LOCATION));
        ci.cancel();
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIFFIIII)V", ordinal = 0))
    private void matamoros$render$logo(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height, float u, float v, int uWidth, int vHeight, int textureWidth, int textureHeight, Operation<Void> original) {
        int centerX = graphics.guiWidth() / 2;
        int centerY = graphics.guiHeight() / 2;
        double d = Math.min((double) graphics.guiWidth() * 0.75D, graphics.guiHeight()) * 0.25D;
        int logoHeight = (int) d;
        int logoWidth = (int) (d * (1639.0D / 242.0D));
        if (logoWidth > (int) (graphics.guiWidth() * 0.88D)) {
            logoWidth = (int) (graphics.guiWidth() * 0.88D);
            logoHeight = (int) (logoWidth * (242.0D / 1639.0D));
        }
        int logoX = centerX - logoWidth / 2;
        int logoY = centerY - logoHeight / 2;
        graphics.blit(texture, logoX, logoY, logoWidth, logoHeight, 204.0F, 135.0F, 1639, 242, 2048, 512);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIFFIIII)V", ordinal = 1))
    private void matamoros$render$cancelSecondBlit(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height, float u, float v, int uWidth, int vHeight, int textureWidth, int textureHeight, Operation<Void> original) {}
}
