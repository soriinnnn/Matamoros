package com.moros.client.feature.world;

import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class UnderworldDimensionEffects extends DimensionSpecialEffects {
    public UnderworldDimensionEffects() {
        super(Float.NaN, false, SkyType.NONE, false, false);
    }

    @Override @NotNull
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return fogColor;
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public float @NotNull [] getSunriseColor(float timeOfDay, float tickDelta) {
        return null;
    }

    public static void initialize() {
        DimensionRenderingRegistry.registerDimensionEffects(com.moros.Matamoros.id("underworld"), new UnderworldDimensionEffects());
    }
}
