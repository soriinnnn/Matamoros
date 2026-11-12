package com.moros.world.moon;

import com.moros.Matamoros;
import com.moros.config.ModConfig;
import net.minecraft.resources.ResourceLocation;

public enum MoonPhaseType {
    NORMAL,
    NEW_MOON,
    FULL_MOON,
    HALO_MOON,
    HARVEST_MOON,
    BLOOD_MOON,
    BLUE_MOON;
    
    private static final ResourceLocation VANILLA_MOON_TEXTURE = ResourceLocation.withDefaultNamespace("textures/environment/moon_phases.png");

    public boolean isSpecial() {
        return this != NORMAL;
    }
    
    public boolean hasCustomTexture() {
        return getTexture() != VANILLA_MOON_TEXTURE;
    }

    public ResourceLocation getTexture() {
        return switch (this) {
            case HALO_MOON -> Matamoros.id("textures/environment/halo_moon.png");
            case HARVEST_MOON -> Matamoros.id("textures/environment/harvest_moon.png");
            case BLOOD_MOON -> Matamoros.id("textures/environment/blood_moon.png");
            case BLUE_MOON -> Matamoros.id("textures/environment/blue_moon.png");
            default -> VANILLA_MOON_TEXTURE;
        };
    }

    public float getScale() {
        return switch (this) {
            case HALO_MOON -> ModConfig.get().moon.halo.moonScale;
            case HARVEST_MOON -> ModConfig.get().moon.harvest.moonScale;
            case BLOOD_MOON -> ModConfig.get().moon.blood.moonScale;
            case BLUE_MOON -> ModConfig.get().moon.blue.moonScale;
            default -> 1.0F;
        };
    }
}
