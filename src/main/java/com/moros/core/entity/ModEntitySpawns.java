package com.moros.core.entity;

import com.moros.Matamoros;
import com.moros.monster.arthropod.WoodSpider;
import com.moros.monster.slime.BlackSlime;
import com.moros.monster.undead.Ghoul;
import com.moros.monster.undead.InvisibleStalker;
import com.moros.monster.undead.Revenant;
import com.moros.monster.undead.Shadow;
import com.moros.monster.undead.Wight;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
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
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.GHOUL, 50, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.SHADOW, 40, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.WIGHT, 40, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.REVENANT, 15, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.spawnsOneOf(EntityType.ZOMBIE)), MobCategory.MONSTER, ModEntities.INVISIBLE_STALKER, 40, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_TAIGA)).or(BiomeSelectors.tag(BiomeTags.IS_JUNGLE))), MobCategory.MONSTER, ModEntities.WOOD_SPIDER, 40, 1, 1);
        Matamoros.LOGGER.info("Registered entity spawns");
    }
}
