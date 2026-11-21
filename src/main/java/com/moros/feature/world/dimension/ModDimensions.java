package com.moros.feature.world.dimension;

import com.moros.Matamoros;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;

public final class ModDimensions {
    public static final ResourceKey<Level> UNDERWORLD_LEVEL = ResourceKey.create(Registries.DIMENSION, Matamoros.id("underworld"));
    public static final ResourceKey<LevelStem> UNDERWORLD_LEVEL_STEM = ResourceKey.create(Registries.LEVEL_STEM, Matamoros.id("underworld"));
    public static final ResourceKey<DimensionType> UNDERWORLD_DIMENSION_TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, Matamoros.id("underworld"));
    public static final ResourceKey<NoiseGeneratorSettings> UNDERWORLD_NOISE_SETTINGS = ResourceKey.create(Registries.NOISE_SETTINGS, Matamoros.id("underworld"));
    public static final ResourceKey<Biome> UNDERWORLD_BIOME = ResourceKey.create(Registries.BIOME, Matamoros.id("underworld"));

    private ModDimensions() {}

    public static void initialize() {}
}
