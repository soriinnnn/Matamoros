package com.moros.feature.world.worldgen;

import com.moros.Matamoros;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ModFeatures {
    public static final Feature<NoneFeatureConfiguration> UNDERWORLD_DUNGEON = register("underworld_dungeon", new UnderworldDungeonFeature(NoneFeatureConfiguration.CODEC));
    public static final Feature<NoneFeatureConfiguration> UNDERWORLD_MUSHROOM_PATCH = register("underworld_mushroom_patch", new UnderworldMushroomPatchFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {}

    public static void initialize() {
        Matamoros.LOGGER.info("Registered features");
    }

    private static <T extends Feature<?>> T register(String name, T feature) {
        return Registry.register(BuiltInRegistries.FEATURE, Matamoros.id(name), feature);
    }
}
