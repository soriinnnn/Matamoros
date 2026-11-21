package com.moros.feature.entity.animal.health;

import com.moros.feature.entity.animal.diet.EatHandler;
import com.moros.foundation.tag.ModTags;
import com.moros.mixin.entity.ai.PathNavigationAccessor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;

public final class EnvironmentScanner {
    private static final int VERTICAL_RADIUS = 2;
    private static final int MAX_CANDIDATES = 16;
    private static final int REGION_PADDING = 8;
    private static final int PATH_ACCURACY = 1;
    
    private EnvironmentScanner() {}

    public static boolean canReachWater(Animal animal, int radius) {
        if (animal.isInWater()) {
            return true;
        }

        Level level = animal.level();
        BlockPos animalPos = animal.blockPosition();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        List<BlockPos> candidates = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -VERTICAL_RADIUS; y <= VERTICAL_RADIUS; y++) {
                    cursor.set(animalPos.getX() + x, animalPos.getY() + y, animalPos.getZ() + z);
                    boolean isWater = level.getFluidState(cursor).is(FluidTags.WATER);
                    boolean isCauldron = level.getBlockState(cursor).is(Blocks.WATER_CAULDRON);
                    if (!isWater && !isCauldron) {
                        continue;
                    }
                    if (isClearAbove(level, cursor)) {
                        candidates.add(cursor.immutable());
                    }
                }
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }
        candidates.sort(Comparator.comparingDouble(candidate -> candidate.distSqr(animalPos)));
        
        Set<BlockPos> targets = new HashSet<>();
        int maxTargets = Math.min(candidates.size(), MAX_CANDIDATES);
        for (int i = 0; i < maxTargets; i++) {
            BlockPos pos = candidates.get(i);
            targets.add(pos.above());
            targets.add(pos);
        }

        PathNavigationAccessor nav = (PathNavigationAccessor) animal.getNavigation();
        Path path = nav.matamoros$createPath(targets, REGION_PADDING, false, PATH_ACCURACY, radius);
        return path != null && path.canReach();
    }

    public static boolean canReachFood(Animal animal, int radius) {
        Level level = animal.level();
        BlockPos animalPos = animal.blockPosition();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        List<BlockPos> candidates = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -VERTICAL_RADIUS; y <= VERTICAL_RADIUS; y++) {
                    cursor.set(animalPos.getX() + x, animalPos.getY() + y, animalPos.getZ() + z);
                    if (EatHandler.isEdibleFor(animal, level, cursor) && isClearAbove(level, cursor)) {
                        candidates.add(cursor.immutable());
                    }
                }
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }
        candidates.sort(Comparator.comparingDouble(candidate -> candidate.distSqr(animalPos)));

        Set<BlockPos> targets = new HashSet<>();
        int maxTargets = Math.min(candidates.size(), MAX_CANDIDATES);
        for (int i = 0; i < maxTargets; i++) {
            BlockPos pos = candidates.get(i);
            targets.add(pos);
            targets.add(pos.above());
        }

        PathNavigationAccessor nav = (PathNavigationAccessor) animal.getNavigation();
        Path path = nav.matamoros$createPath(targets, REGION_PADDING, false, PATH_ACCURACY, radius);
        return path != null && path.canReach();
    }

    public static boolean isStandingOnTurf(Animal animal) {
        BlockPos pos = animal.getOnPos();
        BlockState state = animal.level().getBlockState(pos);
        if (state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS) <= 2) {
            state = animal.level().getBlockState(pos.below());
        }
        return state.is(ModTags.Blocks.GRAZING_TURF);
    }

    private static boolean isClearAbove(Level level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState state = level.getBlockState(above);
        return state.getFluidState().isEmpty() && state.getCollisionShape(level, above).isEmpty();
    }
}
