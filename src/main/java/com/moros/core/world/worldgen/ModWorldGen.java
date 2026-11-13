package com.moros.core.world.worldgen;

import com.moros.Matamoros;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class ModWorldGen {
    public static final ResourceKey<PlacedFeature> BLUE_BERRY_BUSH_PLACED_KEY = createPlacedKey("patch_blue_berry_bush");
    public static final ResourceKey<PlacedFeature> SILVER_ORE_OVERWORLD_PLACED_KEY = createPlacedKey("silver_ore_overworld");
    public static final ResourceKey<PlacedFeature> GRAVEL_PLACED_KEY = createPlacedKey("gravel");
    public static final ResourceKey<PlacedFeature> GRAVEL_UPPER_PLACED_KEY = createPlacedKey("gravel_upper");

    public static void initialize() {
        BiomeModifications.addFeature(
            BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.includeByKey(Biomes.MEADOW)),
            GenerationStep.Decoration.VEGETAL_DECORATION,
            BLUE_BERRY_BUSH_PLACED_KEY
        );
        BiomeModifications.addFeature(
            BiomeSelectors.foundInOverworld(),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            SILVER_ORE_OVERWORLD_PLACED_KEY
        );
        BiomeModifications.addFeature(
            BiomeSelectors.foundInOverworld(),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            GRAVEL_PLACED_KEY
        );
        BiomeModifications.addFeature(
            BiomeSelectors.foundInOverworld(),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            GRAVEL_UPPER_PLACED_KEY
        );
    }

    private static ResourceKey<PlacedFeature> createPlacedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Matamoros.id(name));
    }
}
