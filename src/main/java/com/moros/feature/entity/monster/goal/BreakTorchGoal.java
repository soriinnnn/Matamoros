package com.moros.feature.entity.monster.goal;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

public class BreakTorchGoal extends Goal {
    private final PathfinderMob mob;
    private final TorchSensorGoal sensor;

    public BreakTorchGoal(PathfinderMob mob, TorchSensorGoal sensor) {
        this.mob = mob;
        this.sensor = sensor;
    }

    @Override
    public boolean canUse() {
        if (!this.sensor.hasTarget()) {
            return false;
        }
        return this.mob.blockPosition().distSqr(this.sensor.getTarget()) <= TorchSensorGoal.NEARBY_TORCH_DISTANCE_SQR;
    }

    @Override
    public void start() {
        this.mob.swing(InteractionHand.MAIN_HAND);
        this.mob.level().destroyBlock(this.sensor.getTarget(), true, this.mob);
        this.sensor.clearTarget();
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }
}
