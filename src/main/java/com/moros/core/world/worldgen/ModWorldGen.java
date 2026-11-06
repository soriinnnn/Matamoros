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
    public static final ResourceKey<PlacedFeature> BLUE_BERRY_BUSH_PLACED_KEY = ResourceKey.create(Registries.PLACED_FEATURE, Matamoros.id("patch_blue_berry_bush"));

    public static void initialize() {
        BiomeModifications.addFeature(
            BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.includeByKey(Biomes.MEADOW)), 
            GenerationStep.Decoration.VEGETAL_DECORATION, 
            BLUE_BERRY_BUSH_PLACED_KEY
        );
    }
}
