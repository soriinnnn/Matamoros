package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.feature.entity.monster.arthropod.WoodSpider;
import com.moros.feature.entity.monster.elemental.AbstractEarthElemental;
import com.moros.feature.entity.monster.slime.BlackSlime;
import com.moros.feature.entity.monster.undead.Ghoul;
import com.moros.feature.entity.monster.undead.InvisibleStalker;
import com.moros.feature.entity.monster.undead.Revenant;
import com.moros.feature.entity.monster.undead.Shadow;
import com.moros.feature.entity.monster.undead.Wight;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntitySpawns {
    private ModEntitySpawns() {}

    public static void initialize() {
        SpawnPlacements.register(ModEntities.GHOUL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Ghoul::checkGhoulSpawnRules);
        SpawnPlacements.register(ModEntities.SHADOW, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Shadow::checkShadowSpawnRules);
        SpawnPlacements.register(ModEntities.WIGHT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Wight::checkWightSpawnRules);
        SpawnPlacements.register(ModEntities.REVENANT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Revenant::checkRevenantSpawnRules);
        SpawnPlacements.register(ModEntities.INVISIBLE_STALKER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, InvisibleStalker::checkInvisibleStalkerSpawnRules);
        SpawnPlacements.register(ModEntities.LONGDEAD, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(ModEntities.BONE_LORD, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(ModEntities.WOOD_SPIDER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WoodSpider::checkWoodSpiderSpawnRules);
        SpawnPlacements.register(ModEntities.BLACK_SLIME, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlackSlime::checkBlackSlimeSpawnRules);
        SpawnPlacements.register(ModEntities.STONE_ELEMENTAL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AbstractEarthElemental::checkUndergroundOverworldSpawnRules);
        SpawnPlacements.register(ModEntities.OBSIDIAN_ELEMENTAL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AbstractEarthElemental::checkUndergroundOverworldSpawnRules);
        SpawnPlacements.register(ModEntities.NETHERRACK_ELEMENTAL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules);
        SpawnPlacements.register(ModEntities.END_ROCK_ELEMENTAL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.GHOUL, 50, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.SHADOW, 40, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.WIGHT, 40, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.REVENANT, 15, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.INVISIBLE_STALKER, 40, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_TAIGA)).or(BiomeSelectors.tag(BiomeTags.IS_JUNGLE))), MobCategory.MONSTER, ModEntities.WOOD_SPIDER, 40, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, ModEntities.STONE_ELEMENTAL, 5, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, ModEntities.OBSIDIAN_ELEMENTAL, 2, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether().and(BiomeSelectors.excludeByKey(Biomes.CRIMSON_FOREST, Biomes.WARPED_FOREST, Biomes.BASALT_DELTAS)), MobCategory.MONSTER, ModEntities.NETHERRACK_ELEMENTAL, 5, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.CRIMSON_FOREST, Biomes.WARPED_FOREST), MobCategory.MONSTER, ModEntities.NETHERRACK_ELEMENTAL, 2, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether(), MobCategory.MONSTER, ModEntities.OBSIDIAN_ELEMENTAL, 2, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInTheEnd(), MobCategory.MONSTER, ModEntities.END_ROCK_ELEMENTAL, 10, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInTheEnd(), MobCategory.MONSTER, ModEntities.OBSIDIAN_ELEMENTAL, 1, 1, 1);
        Matamoros.LOGGER.info("Registered entity spawns");
    }
}
