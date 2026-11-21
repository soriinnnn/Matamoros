package com.moros.feature.entity.monster.goal;

import com.moros.feature.entity.animal.ai.goal.sensor.SensorGoal;
import com.moros.foundation.util.Timer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.pathfinder.Path;

public class TorchSensorGoal extends SensorGoal<PathfinderMob> {
    private static final int SENSOR_SCAN_RATE_TICKS = 5;
    private static final int PATH_INTERVAL_TICK = 10;
    private static final int MAX_TORCH_DISTANCE_SQR = 400;
    public static final int NEARBY_TORCH_DISTANCE_SQR = 9;
    
    private final Timer pathTimer;
    private BlockPos targetPos;

    public TorchSensorGoal(PathfinderMob mob) {
        super(mob, SENSOR_SCAN_RATE_TICKS);
        pathTimer = new Timer(PATH_INTERVAL_TICK);
    }

    @Override
    protected void doTick() {
        if (!this.mob.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            this.clearTarget();
            return;
        }
        if (this.hasValidTarget()) {
            this.tryTargetNearbyTorch();
            return;
        }
        if (this.tryTargetNearbyTorch()) {
            return;
        }
        if (pathTimer.updateTimer()) {
            this.tryTargetDistantTorch();
        }
    }

    public BlockPos getTarget() {
        return this.targetPos;
    }

    public boolean hasTarget() {
        return this.targetPos != null;
    }

    public void clearTarget() {
        this.targetPos = null;
    }

    private boolean hasValidTarget() {
        if (this.targetPos == null) {
            return false;
        }
        if (this.mob.blockPosition().distSqr(this.targetPos) <= MAX_TORCH_DISTANCE_SQR && TorchDetector.isTorch(this.mob.level().getBlockState(this.targetPos))) {
            return true;
        }
        this.targetPos = null;
        return false;
    }

    private boolean tryTargetNearbyTorch() {
        BlockPos pos = TorchDetector.findTorchInRange(this.mob, NEARBY_TORCH_DISTANCE_SQR);
        if (pos == null) {
            return false;
        }
        this.targetPos = pos.immutable();
        return true;
    }

    private boolean tryTargetDistantTorch() {
        Path path = TorchDetector.findPathToNearestTorch(this.mob);
        if (path == null) {
            return false;
        }
        this.targetPos = path.getTarget();
        return true;
    }
}
