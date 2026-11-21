package com.moros.feature.entity.animal.ai.goal.sensor;

import java.util.EnumSet;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

public abstract class SensorGoal<T extends PathfinderMob> extends Goal {
    private static final int DEFAULT_SCAN_RATE_TICKS = 10;

    protected final T mob;
    private final int scanRateTicks;
    private int scanCooldown = 0;

    public SensorGoal(T mob) {
        this(mob, DEFAULT_SCAN_RATE_TICKS);
    }

    public SensorGoal(T mob, int scanRateTicks) {
        this.mob = mob;
        this.scanRateTicks = scanRateTicks;
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public boolean canUse() {
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return true;
    }

    @Override
    public void tick() {
        if (this.scanCooldown > 0) {
            this.scanCooldown--;
            return;
        }
        this.scanCooldown = this.scanRateTicks;
        this.doTick();
    }

    protected abstract void doTick();
}
