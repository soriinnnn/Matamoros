package com.moros.feature.entity.monster.goal;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;

import java.util.EnumSet;

public class MoveToTorchGoal extends Goal {
    private final PathfinderMob mob;
    private final TorchSensorGoal sensor;

    public MoveToTorchGoal(PathfinderMob mob, TorchSensorGoal sensor) {
        this.mob = mob;
        this.sensor = sensor;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!this.sensor.hasTarget()) {
            return false;
        }
        return this.mob.blockPosition().distSqr(this.sensor.getTarget()) > TorchSensorGoal.NEARBY_TORCH_DISTANCE_SQR;
    }

    @Override
    public void start() {
        Path path = this.mob.getNavigation().createPath(this.sensor.getTarget(), TorchDetector.PATH_ACCURACY);
        if (path != null) {
            this.mob.getNavigation().moveTo(path, 1.0);
        }
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.sensor.hasTarget() || this.mob.getNavigation().isDone()) {
            return false;
        }
        return this.mob.blockPosition().distSqr(this.sensor.getTarget()) > TorchSensorGoal.NEARBY_TORCH_DISTANCE_SQR;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }
}
