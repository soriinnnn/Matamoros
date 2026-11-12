package com.moros.client.world.moon;

import com.moros.Matamoros;
import com.moros.config.ModConfig;
import com.moros.world.moon.MoonPhaseType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public record MoonRenderData(
    ResourceLocation texture, 
    float scale, 
    float brightness, 
    Vec3 skyColor, 
    Vec3 fogColor
) {
    public static final ResourceLocation DEFAULT_MOON_TEXTURE = ResourceLocation.withDefaultNamespace("textures/environment/moon_phases.png");
    public static final ResourceLocation BLOOD_MOON_TEXTURE = Matamoros.id("textures/environment/blood_moon.png");
    public static final ResourceLocation BLUE_MOON_TEXTURE = Matamoros.id("textures/environment/blue_moon.png");
    public static final ResourceLocation HARVEST_MOON_TEXTURE = Matamoros.id("textures/environment/harvest_moon.png");
    public static final ResourceLocation HALO_MOON_TEXTURE = Matamoros.id("textures/environment/halo_moon.png");
    
    private static final Map<MoonPhaseType, MoonRenderData> RENDER_DATA = createMap();

    public boolean hasCustomTexture() {
        return !DEFAULT_MOON_TEXTURE.equals(this.texture);
    }

    public boolean hasCustomSkyColor() {
        return this.skyColor != null;
    }

    public boolean hasCustomFogColor() {
        return this.fogColor != null;
    }

    public static MoonRenderData of(MoonPhaseType phase) {
        return RENDER_DATA.getOrDefault(phase, RENDER_DATA.get(MoonPhaseType.FULL_MOON));
    }

    public static Map<MoonPhaseType, MoonRenderData> getMap() {
        return RENDER_DATA;
    }

    private static Map<MoonPhaseType, MoonRenderData> createMap() {
        Map<MoonPhaseType, MoonRenderData> map = new EnumMap<>(MoonPhaseType.class);
        map.put(MoonPhaseType.BLOOD_MOON, new MoonRenderData(
                BLOOD_MOON_TEXTURE,
                ModConfig.get().moon.blood.moonScale,
                0.35F,
                new Vec3(0.075, 0.010, 0.010),
                new Vec3(0.085, 0.012, 0.012)
        ));
        map.put(MoonPhaseType.BLUE_MOON, new MoonRenderData(
                BLUE_MOON_TEXTURE,
                ModConfig.get().moon.blue.moonScale,
                1.05F,
                null,
                null
        ));
        map.put(MoonPhaseType.HARVEST_MOON, new MoonRenderData(
                HARVEST_MOON_TEXTURE,
                ModConfig.get().moon.harvest.moonScale,
                1.0F,
                null,
                null
        ));
        map.put(MoonPhaseType.HALO_MOON, new MoonRenderData(
                HALO_MOON_TEXTURE,
                ModConfig.get().moon.halo.moonScale,
                1.15F,
                null,
                null
        ));
        map.put(MoonPhaseType.FULL_MOON, new MoonRenderData(
                DEFAULT_MOON_TEXTURE,
                1.0F,
                1.0F,
                null,
                null
        ));
        map.put(MoonPhaseType.WANING_GIBBOUS, new MoonRenderData(
                DEFAULT_MOON_TEXTURE,
                1.0F,
                0.75F,
                null,
                null
        ));
        map.put(MoonPhaseType.WAXING_GIBBOUS, new MoonRenderData(
                DEFAULT_MOON_TEXTURE,
                1.0F,
                0.75F,
                null,
                null
        ));
        map.put(MoonPhaseType.LAST_QUARTER, new MoonRenderData(
                DEFAULT_MOON_TEXTURE,
                1.0F,
                0.50F,
                null,
                null
        ));
        map.put(MoonPhaseType.FIRST_QUARTER, new MoonRenderData(
                DEFAULT_MOON_TEXTURE,
                1.0F,
                0.50F,
                null,
                null
        ));
        map.put(MoonPhaseType.WANING_CRESCENT, new MoonRenderData(
                DEFAULT_MOON_TEXTURE,
                1.0F,
                0.25F,
                null,
                null
        ));
        map.put(MoonPhaseType.WAXING_CRESCENT, new MoonRenderData(
                DEFAULT_MOON_TEXTURE,
                1.0F,
                0.25F,
                null,
                null
        ));
        map.put(MoonPhaseType.NEW_MOON, new MoonRenderData(
                DEFAULT_MOON_TEXTURE,
                1.0F,
                0.0F,
                null,
                null
        ));
        return Collections.unmodifiableMap(map);
    }
}
