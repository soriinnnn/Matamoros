package com.moros.client.mixin.renderer;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.moros.client.feature.world.moon.MoonRenderData;
import com.moros.client.feature.world.moon.MoonRendererHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow
    private ClientLevel level;

    @ModifyArg(method = "renderSky", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V", ordinal = 1), index = 1)
    private ResourceLocation matamoros$renderSky$moonTexture(ResourceLocation original) {
        if (level.dimension() != Level.OVERWORLD) {
            return original;
        }
        return MoonRendererHelper.getMoonData(level).texture();
    }

    @WrapOperation(method = "renderSky", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V", ordinal = 2))
    private void matamoros$renderSky$renderMoon(MeshData meshData, Operation<Void> original, @Local(name = "poseStack") PoseStack poseStack) {
        if (level.dimension() != Level.OVERWORLD) {
            original.call(meshData);
            return;
        }
        MoonRenderData data = MoonRendererHelper.getMoonData(level);
        if (data.hasCustomTexture()) {
            meshData.close();
            MoonRendererHelper.renderMoonPhase(this.level, poseStack.last().pose());
            return;
        }
        original.call(meshData);
    }

    @WrapOperation(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getSkyColor(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 matamoros$renderSky$skyColor(ClientLevel level, Vec3 cameraPos, float partialTicks, Operation<Vec3> original) {
        if (level.dimension() != Level.OVERWORLD) {
            return original.call(level, cameraPos, partialTicks);
        }
        return MoonRendererHelper.getAdjustedSkyColor(level, original.call(level, cameraPos, partialTicks), partialTicks);
    }
}
