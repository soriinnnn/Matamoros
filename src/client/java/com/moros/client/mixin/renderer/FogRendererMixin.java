package com.moros.client.mixin.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.moros.client.world.moon.MoonRenderData;
import com.moros.client.world.moon.MoonRendererHelper;
import com.moros.config.ModConfig;
import com.moros.world.TimeHelper;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Shadow
    private static float fogRed;
    @Shadow
    private static float fogGreen;
    @Shadow
    private static float fogBlue;

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void matamoros$setupColor$applyBloodMoonFog(Camera camera, float partialTicks, ClientLevel level, int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
        if (!ModConfig.get().moon.blood.redFog || level.dimension() != Level.OVERWORLD) {
            return;
        }
        MoonRenderData data = MoonRendererHelper.getMoonData(level);
        if (!data.hasCustomFogColor()) {
            return;
        }
        float factor = TimeHelper.getNightFactor(level.getDayTime(), partialTicks);
        if (factor <= 0.0F) {
            return;
        }
        fogRed = Mth.lerp(factor, fogRed, (float) data.fogColor().x);
        fogGreen = Mth.lerp(factor, fogGreen, (float) data.fogColor().y);
        fogBlue = Mth.lerp(factor, fogBlue, (float) data.fogColor().z);
        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }
}
