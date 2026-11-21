package com.moros.client.feature.world.moon;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.moon.MoonCycleCalculator;
import com.moros.feature.world.moon.MoonPhaseType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class MoonRendererHelper {
    private static final float MOON_SIZE = 20.0F;
    private static final float SKY_DISTANCE = 100.0F;
    private static final float LIGHTMAP_BASE = 0.05F;
    private static final float LIGHTMAP_RANGE = 0.95F;
    
    private static MoonPhaseType moonPhase = null;

    private MoonRendererHelper() {}

    public static void setMoonPhase(MoonPhaseType phase) {
        moonPhase = phase;
    }

    public static MoonPhaseType getMoonPhase(ClientLevel level) {
        if (moonPhase != null) {
            return moonPhase;
        }
        return MoonCycleCalculator.calculate(level.getDayTime());
    }

    public static MoonRenderData getMoonData(ClientLevel level) {
        return MoonRenderData.of(getMoonPhase(level));
    }

    public static float getAdjustedSkyLight(ClientLevel level, float original, float partialTicks) {
        float factor = TimeHelper.getNightFactor(level.getDayTime(), partialTicks);
        if (factor <= 0.0F) {
            return original;
        }
        MoonRenderData data = getMoonData(level);
        float targetG = Mth.lerp(data.brightness(), ModConfig.get().moon.lighting.newMoonAmbientLight, ModConfig.get().moon.lighting.fullMoonAmbientLight);
        float targetF = (targetG - LIGHTMAP_BASE) / LIGHTMAP_RANGE;
        float adjusted = Mth.lerp(factor, original, targetF);
        return Mth.clamp(adjusted, 0.0F, 1.0F);
    }

    public static Vec3 getAdjustedSkyColor(ClientLevel level, Vec3 original, float partialTicks) {
        MoonRenderData data = getMoonData(level);
        if (!data.hasCustomSkyColor()) {
            return original;
        }
        float factor = TimeHelper.getNightFactor(level.getDayTime(), partialTicks);
        if (factor <= 0.0F) {
            return original;
        }
        double r = Mth.lerp(factor, original.x, data.skyColor().x);
        double g = Mth.lerp(factor, original.y, data.skyColor().y);
        double b = Mth.lerp(factor, original.z, data.skyColor().z);
        return new Vec3(r, g, b);
    }

    public static void renderMoonPhase(ClientLevel level, Matrix4f matrix4f) {
        Tesselator tesselator = Tesselator.getInstance();
        MoonRenderData data = getMoonData(level);
        float size = MOON_SIZE * data.scale();
        
        BufferBuilder bufferBuilder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.addVertex(matrix4f, -size, -SKY_DISTANCE, size).setUv(1.0F, 1.0F);
        bufferBuilder.addVertex(matrix4f, size, -SKY_DISTANCE, size).setUv(0.0F, 1.0F);
        bufferBuilder.addVertex(matrix4f, size, -SKY_DISTANCE, -size).setUv(0.0F, 0.0F);
        bufferBuilder.addVertex(matrix4f, -size, -SKY_DISTANCE, -size).setUv(1.0F, 0.0F);
        BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
    }
}
