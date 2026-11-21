package com.moros.client.mixin.renderer;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.client.feature.world.moon.MoonRendererHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @WrapOperation(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getSkyDarken(F)F"))
    private float matamoros$updateLightTexture$adjustSkyLight(ClientLevel level, float partialTicks, Operation<Float> original) {
        if (level.dimension() != Level.OVERWORLD) {
            return original.call(level, partialTicks);
        }
        return MoonRendererHelper.getAdjustedSkyLight(level, original.call(level, partialTicks), partialTicks);
    }
}
