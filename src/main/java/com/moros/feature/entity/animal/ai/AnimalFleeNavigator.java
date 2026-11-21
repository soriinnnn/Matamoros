package com.moros.feature.entity.animal.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public final class AnimalFleeNavigator {
    private static final double SIMPLE_FLEE_DISTANCE = 4.0D;
    private static final double SMART_FLEE_DISTANCE = 10.0D;
    private static final double[] FLEE_DISTANCE_MULTIPLIERS = {0.8D, 1.0D, 1.2D};
    private static final double[] FLEE_ANGLE_OFFSETS_DEGREES = {0.0D, 30.0D, -30.0D, 60.0D, -60.0D, 90.0D, -90.0D};
    private static final int MAX_PATHFINDING_ATTEMPTS = 8;
    private static final int MAX_VERTICAL_SEARCH_RANGE = 16;

    private record Candidate(Vec3 pos, double multiplier, double degrees) {}

    private AnimalFleeNavigator() {}

    public static boolean moveToPath(PathfinderMob mob, Path path, double speedModifier) {
        if (path == null) {
            return false;
        }
        return mob.getNavigation().moveTo(path, speedModifier);
    }

    public static Path findSimpleFleePath(PathfinderMob mob, Vec3 threatPos) {
        return mob.getNavigation().createPath(findSimpleFleeBlockPos(mob, threatPos), 0);
    }

    public static BlockPos findSimpleFleeBlockPos(PathfinderMob mob, Vec3 threatPos) {
        if (threatPos == null) {
            return null;
        }
        Vec3 mobPos = mob.position();

        Vec3 awayDir = new Vec3(mobPos.x - threatPos.x, 0.0D, mobPos.z - threatPos.z);
        if (awayDir.lengthSqr() < 1.0E-4D) {
            double rad = mob.getRandom().nextDouble() * Math.PI * 2.0D;
            awayDir = new Vec3(Math.cos(rad), 0.0D, Math.sin(rad));
        }
        awayDir = awayDir.normalize();

        return BlockPos.containing(mobPos.x + awayDir.x * SIMPLE_FLEE_DISTANCE, mobPos.y, mobPos.z + awayDir.z * SIMPLE_FLEE_DISTANCE);
    }

    public static Path findSmartFleePath(PathfinderMob mob, Vec3 threatPos) {
        Vec3 mobPos = mob.position();

        Vec3 awayDir = new Vec3(mobPos.x - threatPos.x, 0.0D, mobPos.z - threatPos.z);
        if (awayDir.lengthSqr() < 1.0E-4D) {
            double rad = mob.getRandom().nextDouble() * Math.PI * 2.0D;
            awayDir = new Vec3(Math.cos(rad), 0.0D, Math.sin(rad));
        }
        awayDir = awayDir.normalize();

        boolean coinFlip = mob.getRandom().nextBoolean();
        List<Candidate> candidates = new ArrayList<>(FLEE_ANGLE_OFFSETS_DEGREES.length * FLEE_DISTANCE_MULTIPLIERS.length);

        for (double offset : FLEE_ANGLE_OFFSETS_DEGREES) {
            double deg = coinFlip ? offset : -offset;
            double rad = Math.toRadians(deg);
            double cos = Math.cos(rad);
            double sin = Math.sin(rad);

            Vec3 dir = new Vec3(awayDir.x * cos - awayDir.z * sin, 0.0D, awayDir.x * sin + awayDir.z * cos);
            for (double multiplier : FLEE_DISTANCE_MULTIPLIERS) {
                double fleeDistance = SMART_FLEE_DISTANCE * multiplier;
                Vec3 groundPos = findWalkableGround(mob, mobPos.add(dir.x * fleeDistance, 0.0D, dir.z * fleeDistance));
                if (groundPos == null || !isAwayFrom(groundPos, threatPos, mobPos)) {
                    continue;
                }
                candidates.add(new Candidate(groundPos, multiplier, deg));
            }
        }
        candidates.sort(Comparator.comparingDouble(Candidate::multiplier).thenComparingDouble(candidate -> Math.abs(candidate.degrees)));

        int checks = 0;
        for (Candidate candidate : candidates) {
            if (checks >= MAX_PATHFINDING_ATTEMPTS) {
                break;
            }
            checks += 1;
            Path path = mob.getNavigation().createPath(candidate.pos.x, candidate.pos.y, candidate.pos.z, 0);
            if (path != null && path.canReach()) {
                return path;
            }
        }
        return null;
    }

    private static Vec3 findWalkableGround(PathfinderMob mob, Vec3 pos) {
        Level level = mob.level();
        BlockPos.MutableBlockPos cursor = BlockPos.containing(pos.x, mob.blockPosition().getY(), pos.z).mutable();
        int minWorldHeight = level.getMinBuildHeight();
        int maxWorldHeight = level.getMaxBuildHeight();

        int count = 0;
        if (hasCollision(level, cursor)) {
            while (cursor.getY() < maxWorldHeight && count < MAX_VERTICAL_SEARCH_RANGE && hasCollision(level, cursor)) {
                cursor.move(Direction.UP);
                count++;
            }
            if (hasCollision(level, cursor)) {
                return null;
            }
        } else {
            while (cursor.getY() > minWorldHeight && count < MAX_VERTICAL_SEARCH_RANGE && !hasCollision(level, cursor)) {
                cursor.move(Direction.DOWN);
                count++;
            }
            if (!hasCollision(level, cursor)) {
                return null;
            }
            cursor.move(Direction.UP);
        }
        if (cursor.getY() <= minWorldHeight || cursor.getY() >= maxWorldHeight) {
            return null;
        }

        return Vec3.atBottomCenterOf(cursor);
    }

    private static boolean isAwayFrom(Vec3 pos, Vec3 from, Vec3 mobPos) {
        return pos.distanceToSqr(from) > mobPos.distanceToSqr(from);
    }

    private static boolean hasCollision(Level level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
}
