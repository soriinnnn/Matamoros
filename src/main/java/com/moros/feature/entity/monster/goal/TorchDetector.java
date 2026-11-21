package com.moros.feature.entity.monster.goal;

import com.moros.foundation.tag.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;

public final class TorchDetector {
    public static final int PATH_ACCURACY = 3;
    private static final int PATH_SEARCH_HORIZONTAL_RADIUS = 16;
    private static final int PATH_SEARCH_VERTICAL_RADIUS = 4;
    private static final int NEARBY_HORIZONTAL_RADIUS = 3;
    private static final int NEARBY_VERTICAL_RADIUS = 2;
    private static final int MAX_ATTEMPTS = 5;

    private TorchDetector() {}

    public static boolean isTorch(BlockState state) {
        return state.is(ModTags.Blocks.TORCHES);
    }

    public static Path findPathToNearestTorch(PathfinderMob mob) {
        Level level = mob.level();
        BlockPos origin = mob.blockPosition();
        int attempts = 0;
        for (BlockPos pos : BlockPos.withinManhattan(origin, PATH_SEARCH_HORIZONTAL_RADIUS, PATH_SEARCH_VERTICAL_RADIUS, PATH_SEARCH_HORIZONTAL_RADIUS)) {
            if (!isTorch(level.getBlockState(pos))) {
                continue;
            }
            Path path = mob.getNavigation().createPath(pos, PATH_ACCURACY);
            if (path != null && path.canReach()) {
                return path;
            }
            attempts += 1;
            if (attempts >= MAX_ATTEMPTS) {
                break;
            }
        }
        return null;
    }

    public static BlockPos findTorchInRange(PathfinderMob mob, double rangeSqr) {
        Level level = mob.level();
        BlockPos origin = mob.blockPosition();
        
        for (BlockPos pos : BlockPos.withinManhattan(origin, NEARBY_HORIZONTAL_RADIUS, NEARBY_VERTICAL_RADIUS, NEARBY_HORIZONTAL_RADIUS)) {
            if (origin.distSqr(pos) <= rangeSqr && isTorch(level.getBlockState(pos))) {
                return pos.immutable();
            }
        }
        return null;
    }
}
