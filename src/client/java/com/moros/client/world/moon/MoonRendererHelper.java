package com.moros.client.world.moon;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.moros.config.ModConfig;
import com.moros.config.MoonConfig;
import com.moros.world.moon.MoonCycleCalculator;
import com.moros.world.moon.MoonEventHandler;
import com.moros.world.moon.MoonPhaseType;
import net.minecraft.client.multiplayer.ClientLevel;
import org.joml.Matrix4f;

public final class MoonRendererHelper {
    private static final float MOON_SIZE = 20.0F;
    private static final float SKY_DISTANCE = 100.0F;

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

    public static float getAdjustedSkyLight(ClientLevel level, float original) {
        if (!MoonEventHandler.isNight(level)) {
            return original;
        }
        float adjusted = getAdjustedSkyLight(getMoonPhase(level), original);
        return Math.clamp(adjusted, 0.0F, 1.0F);
    }

    public static void renderMoonPhase(ClientLevel level, Matrix4f matrix4f) {
        MoonPhaseType phase = getMoonPhase(level);
        float size = MOON_SIZE * phase.getScale();

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.addVertex(matrix4f, -size, -SKY_DISTANCE, size).setUv(1.0F, 1.0F);
        bufferBuilder.addVertex(matrix4f, size, -SKY_DISTANCE, size).setUv(0.0F, 1.0F);
        bufferBuilder.addVertex(matrix4f, size, -SKY_DISTANCE, -size).setUv(0.0F, 0.0F);
        bufferBuilder.addVertex(matrix4f, -size, -SKY_DISTANCE, -size).setUv(1.0F, 0.0F);
        BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
    }
    
    private static float getAdjustedSkyLight(MoonPhaseType phase, float original) {
        MoonConfig config = ModConfig.get().moon;
        return switch (phase) {
            case NEW_MOON -> original * config.lighting.newMoonLightMultiplier;
            case FULL_MOON -> original * config.lighting.fullMoonLightMultiplier + config.lighting.fullMoonLightBonus;
            default -> original;
        };
    }
}
