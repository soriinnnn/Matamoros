package com.moros.feature.entity.animal.ai.goal;

import java.util.EnumSet;
import com.moros.feature.entity.animal.panic.PanicHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AnimalPanicGoal extends Goal {
    private static final int WATER_CHECK_DISTANCE_VERTICAL = 1;
    private static final int WATER_CHECK_DISTANCE_HORIZONTAL = 5;
    private static final int RANDOM_POS_HORIZONTAL_RANGE = 5;
    private static final int RANDOM_POS_VERTICAL_RANGE = 4;
    
    protected final PathfinderMob mob;
    private final double speedModifier;

    public AnimalPanicGoal(PathfinderMob mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return PanicHandler.isPanicking(this.mob);
    }

    @Override
    public boolean canContinueToUse() {
        return PanicHandler.isPanicking(this.mob) && !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        BlockPos targetPos = null;  
        if (this.mob.isOnFire()) {
            targetPos = findNearestWaterBlockPos(this.mob, this.mob.level());
        }
        if (targetPos == null) {
            targetPos = findRandomBlockPos(this.mob);
        }
        if (targetPos != null) {
            this.mob.getNavigation().moveTo(targetPos.getX() + 0.5D, targetPos.getY(), targetPos.getZ() + 0.5D, this.speedModifier);
        }
    }

    @Override
    public void tick() {
        if (this.mob instanceof TamableAnimal tamable && !tamable.unableToMoveToOwner() && tamable.shouldTryTeleportToOwner()) {
            tamable.tryToTeleportToOwner();
        }
    }
    
    private static BlockPos findNearestWaterBlockPos(PathfinderMob mob, Level level) {
        BlockPos blockPos = mob.blockPosition();
        if (!level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty()) {
            return null;
        }
        return BlockPos.findClosestMatch(mob.blockPosition(), WATER_CHECK_DISTANCE_HORIZONTAL, WATER_CHECK_DISTANCE_VERTICAL, 
            pos -> level.getFluidState(pos).is(FluidTags.WATER) && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()).orElse(null);
    }

    private static BlockPos findRandomBlockPos(PathfinderMob mob) {
        Vec3 pos = DefaultRandomPos.getPos(mob, RANDOM_POS_HORIZONTAL_RANGE, RANDOM_POS_VERTICAL_RANGE);
        if (pos == null) {
            return null;
        }
        return BlockPos.containing(pos);
    }
}
