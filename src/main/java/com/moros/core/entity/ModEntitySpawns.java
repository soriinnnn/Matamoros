package com.moros.core.entity;

import com.moros.Matamoros;
import com.moros.monster.undead.Ghoul;
import com.moros.monster.undead.Shadow;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntitySpawns {
    private ModEntitySpawns() {}

    public static void initialize() {
        SpawnPlacements.register(ModEntities.GHOUL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Ghoul::checkGhoulSpawnRules);
        SpawnPlacements.register(ModEntities.SHADOW, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Shadow::checkShadowSpawnRules);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.GHOUL, 50, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.SHADOW, 40, 1, 1);
        Matamoros.LOGGER.info("Registered entity spawns");
    }
}
