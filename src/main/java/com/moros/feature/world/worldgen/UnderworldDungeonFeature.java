package com.moros.feature.world.worldgen;

import com.mojang.serialization.Codec;
import com.moros.Matamoros;
import com.moros.config.ModConfig;
import com.moros.foundation.registry.ModEntities;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.storage.loot.LootTable;

public class UnderworldDungeonFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();
    private static final BlockState WALL_BLOCK = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
    private static final ResourceKey<LootTable> UNDERWORLD_DUNGEON_LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE, Matamoros.id("chests/underworld_dungeon"));

    private static final int FLOOR_Y = -1;
    private static final int ENTRANCE_Y = 0;
    private static final int CEILING_Y = 4;
    private static final int MIN_OPENINGS = 1;
    private static final int MAX_OPENINGS = 5;

    private static final int CHEST_COUNT = 2;
    private static final int CHEST_ATTEMPTS = 3;

    public UnderworldDungeonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModConfig.get().world.structures.generateUnderworldDungeons) {
            return false;
        }
        Predicate<BlockState> replaceable = Feature.isReplaceable(BlockTags.FEATURES_CANNOT_REPLACE);
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        WorldGenLevel level = context.level();
        int halfX = random.nextInt(2) + 2;
        int halfZ = random.nextInt(2) + 2;
        int minX = -halfX - 1;
        int maxX = halfX + 1;
        int minZ = -halfZ - 1;
        int maxZ = halfZ + 1;
        if (!this.hasValidBounds(level, origin, minX, maxX, minZ, maxZ)) {
            return false;
        }
        this.carveAndBuildChamber(level, origin, minX, maxX, minZ, maxZ, replaceable);
        this.placeChests(level, random, origin, halfX, halfZ, replaceable);
        this.placeSpawner(level, random, origin, replaceable);
        return true;
    }

    private boolean isSolidBlock(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }

    private boolean hasValidBounds(WorldGenLevel level, BlockPos origin, int minX, int maxX, int minZ, int maxZ) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int openings = 0;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!isSolidBlock(level, cursor.setWithOffset(origin, x, FLOOR_Y, z)) || !isSolidBlock(level, cursor.setWithOffset(origin, x, CEILING_Y, z))) {
                    return false;
                }
                boolean isPerimeter = x == minX || x == maxX || z == minZ || z == maxZ;
                if (!isPerimeter) {
                    continue;
                }
                cursor.setWithOffset(origin, x, ENTRANCE_Y, z);
                if (level.isEmptyBlock(cursor) && level.isEmptyBlock(cursor.above())) {
                    openings++;
                }
            }
        }
        return openings >= MIN_OPENINGS && openings <= MAX_OPENINGS;
    }

    private void carveAndBuildChamber(WorldGenLevel level, BlockPos origin, int minX, int maxX, int minZ, int maxZ, Predicate<BlockState> replaceable) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean wallColumn = x == minX || x == maxX || z == minZ || z == maxZ;
                for (int y = CEILING_Y; y >= FLOOR_Y; y--) {
                    pos.setWithOffset(origin, x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.is(Blocks.CHEST) || state.is(Blocks.SPAWNER)) {
                        continue;
                    }
                    boolean boundary = wallColumn || y == FLOOR_Y || y == CEILING_Y;
                    if (!boundary) {
                        this.safeSetBlock(level, pos, AIR, replaceable);
                    }
                    else if (this.isSolidBlock(level, pos)) {
                        this.safeSetBlock(level, pos, WALL_BLOCK, replaceable);
                    }
                }
            }
        }
    }

    private void placeChests(WorldGenLevel level, RandomSource random, BlockPos origin, int halfX, int halfZ, Predicate<BlockState> replaceable) {
        for (int chestIndex = 0; chestIndex < CHEST_COUNT; chestIndex++) {
            for (int attempt = 0; attempt < CHEST_ATTEMPTS; attempt++) {
                BlockPos pos = origin.offset(random.nextIntBetweenInclusive(-halfX, halfX), 0, random.nextIntBetweenInclusive(-halfZ, halfZ));
                if (this.tryPlaceChest(level, random, pos, replaceable)) {
                    break;
                }
            }
        }
    }

    private boolean tryPlaceChest(WorldGenLevel level, RandomSource random, BlockPos pos, Predicate<BlockState> replaceable) {
        if (!level.isEmptyBlock(pos) || !this.isSolidBlock(level, pos.below()) || this.hasAdjacentChest(level, pos) || this.countAdjacentSolids(level, pos) != 1) {
            return false;
        }
        this.safeSetBlock(level, pos, StructurePiece.reorient(level, pos, Blocks.CHEST.defaultBlockState()), replaceable);
        if (!level.getBlockState(pos).is(Blocks.CHEST)) {
            return false;
        }
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, UNDERWORLD_DUNGEON_LOOT_TABLE);
        return true;
    }

    private boolean hasAdjacentChest(LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(dir)).is(Blocks.CHEST)) {
                return true;
            }
        }
        return false;
    }

    private int countAdjacentSolids(WorldGenLevel level, BlockPos pos) {
        int solidCount = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (this.isSolidBlock(level, pos.relative(direction))) {
                solidCount++;
            }
        }
        return solidCount;
    }

    private void placeSpawner(WorldGenLevel level, RandomSource random, BlockPos origin, Predicate<BlockState> replaceable) {
        this.safeSetBlock(level, origin, Blocks.SPAWNER.defaultBlockState(), replaceable);
        if (level.getBlockEntity(origin) instanceof SpawnerBlockEntity spawnerBlockEntity) {
            spawnerBlockEntity.setEntityId(ModEntities.LONGDEAD, random);
        }
    }
}
