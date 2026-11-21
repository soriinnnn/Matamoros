package com.moros.feature.world.worldgen;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class UnderworldMushroomPatchFeature extends Feature<NoneFeatureConfiguration> {
    private static final HugeMushroomFeatureConfiguration HUGE_BROWN_CONFIG = createConfig(Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState().setValue(HugeMushroomBlock.UP, true).setValue(HugeMushroomBlock.DOWN, false), 3);
    private static final HugeMushroomFeatureConfiguration HUGE_RED_CONFIG = createConfig(Blocks.RED_MUSHROOM_BLOCK.defaultBlockState().setValue(HugeMushroomBlock.DOWN, false), 2);
    
    private static final int MIN_PATCH_RADIUS = 2;
    private static final int MAX_PATCH_RADIUS = 3;
    private static final int SMALL_MUSHROOM_CHANCE = 4;
    private static final int WRONG_MUSHROOM_CHANCE = 4;
    private static final int MAX_Y_SEARCH = 1;
    private static final int MIN_Y_SEARCH = -1;
    private static final int EDGE_NOISE = 2;

    public UnderworldMushroomPatchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static HugeMushroomFeatureConfiguration createConfig(BlockState capState, int foliageRadius) {
        BlockState stemState = Blocks.MUSHROOM_STEM.defaultBlockState().setValue(HugeMushroomBlock.UP, false).setValue(HugeMushroomBlock.DOWN, false);
        return new HugeMushroomFeatureConfiguration(BlockStateProvider.simple(capState), BlockStateProvider.simple(stemState), foliageRadius);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        if (!level.isEmptyBlock(origin)) {
            return false;
        }
        
        BlockPos floorPos = origin.below();
        BlockState floorState = level.getBlockState(floorPos);
        if (!this.isReplaceableFloor(floorState)) {
            return false;
        }
        level.setBlock(floorPos, Blocks.MYCELIUM.defaultBlockState(), Block.UPDATE_CLIENTS);
        
        boolean isRed = random.nextBoolean();
        if (!this.placeHugeMushroom(context, level, origin, random, isRed)) {
            level.setBlock(floorPos, floorState, Block.UPDATE_CLIENTS);
            return false;
        }
        this.spreadMyceliumAndSmallMushrooms(level, floorPos, random, isRed);
        return true;
    }

    private boolean placeHugeMushroom(FeaturePlaceContext<NoneFeatureConfiguration> context, WorldGenLevel level, BlockPos origin, RandomSource random, boolean isRed) {
        Feature<HugeMushroomFeatureConfiguration> feature = isRed ? Feature.HUGE_RED_MUSHROOM : Feature.HUGE_BROWN_MUSHROOM;
        HugeMushroomFeatureConfiguration config = isRed ? HUGE_RED_CONFIG : HUGE_BROWN_CONFIG;
        return feature.place(new FeaturePlaceContext<>(Optional.empty(), level, context.chunkGenerator(), random, origin, config));
    }

    private void spreadMyceliumAndSmallMushrooms(WorldGenLevel level, BlockPos centerFloor, RandomSource random, boolean isRed) {
        int radius = random.nextIntBetweenInclusive(MIN_PATCH_RADIUS, MAX_PATCH_RADIUS);
        int radiusSq = radius * radius;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if ((dx == 0 && dz == 0) || !isInsidePatch(dx, dz, radiusSq, random)) {
                    continue;
                }
                BlockPos floorPos = this.findExposedFloor(level, cursor, centerFloor, dx, dz);
                if (floorPos == null || !level.ensureCanWrite(floorPos)) {
                    continue;
                }
                level.setBlock(floorPos, Blocks.MYCELIUM.defaultBlockState(), Block.UPDATE_CLIENTS);
                this.tryPlaceSmallMushroom(level, floorPos.above(), random, isRed);
            }
        }
    }

    private void tryPlaceSmallMushroom(WorldGenLevel level, BlockPos pos, RandomSource random, boolean isRed) {
        if (level.isEmptyBlock(pos) && random.nextInt(SMALL_MUSHROOM_CHANCE) == 0) {
            level.setBlock(pos, this.pickSmallMushroom(random, isRed), Block.UPDATE_CLIENTS);
        }
    }

    private BlockState pickSmallMushroom(RandomSource random, boolean preferRed) {
        boolean placeRed = (random.nextInt(WRONG_MUSHROOM_CHANCE) != 0) == preferRed;
        return placeRed ? Blocks.RED_MUSHROOM.defaultBlockState() : Blocks.BROWN_MUSHROOM.defaultBlockState();
    }

    private BlockPos findExposedFloor(WorldGenLevel level, BlockPos.MutableBlockPos cursor, BlockPos centerFloor, int dx, int dz) {
        for (int dy = MAX_Y_SEARCH; dy >= MIN_Y_SEARCH; dy--) {
            cursor.setWithOffset(centerFloor, dx, dy, dz);
            if (this.isReplaceableFloor(level.getBlockState(cursor)) && level.isEmptyBlock(cursor.above())) {
                return cursor.immutable();
            }
        }
        return null;
    }
    
    private boolean isReplaceableFloor(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.COBBLED_DEEPSLATE) || state.is(Blocks.NETHERRACK) || state.is(Blocks.MOSS_BLOCK) || state.is(BlockTags.MUSHROOM_GROW_BLOCK);
    }

    private static boolean isInsidePatch(int dx, int dz, int radiusSq, RandomSource random) {
        return dx * dx + dz * dz <= radiusSq + random.nextInt(EDGE_NOISE);
    }
}
