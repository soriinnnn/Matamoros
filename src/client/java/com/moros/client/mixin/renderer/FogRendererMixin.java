package com.moros.client.mixin.renderer;

import com.moros.client.world.moon.MoonRendererHelper;
import com.moros.config.ModConfig;
import com.moros.world.moon.MoonEventHandler;
import com.moros.world.moon.MoonPhaseType;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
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
        if (!ModConfig.get().moon.blood.redFog || level.dimension() != Level.OVERWORLD || !MoonEventHandler.isNight(level) || MoonRendererHelper.getMoonPhase(level) != MoonPhaseType.BLOOD_MOON) {
            return;
        }
        fogRed = Math.max(fogRed, 0.45F);
        fogGreen *= 0.15F;
        fogBlue *= 0.15F;
    }
}
