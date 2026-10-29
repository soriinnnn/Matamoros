package com.moros.core.entity.fear.behaviour;

import com.moros.core.entity.fear.sensor.ThreatSensor;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class AnimalLeapAtTargetGoal extends Goal {
    private static final int LEAP_COOLDOWN_TICKS = 20;

    protected final Mob mob;
    private final ThreatSensor sensor;

    private LivingEntity target;
    private int cooldown = 0;
    private final float leapHeight;
    private final float minDistanceSqr;
    private final float maxDistanceSqr;

    public AnimalLeapAtTargetGoal(Mob mob, ThreatSensor sensor, float leapHeight) {
        this(mob, sensor, leapHeight, 0.0F, 4.0F);
    }

    public AnimalLeapAtTargetGoal(Mob mob, ThreatSensor sensor, float leapHeight, float minDistance, float maxDistance) {
        this.mob = mob;
        this.sensor = sensor;
        this.leapHeight = leapHeight;
        this.minDistanceSqr = minDistance * minDistance;
        this.maxDistanceSqr = maxDistance * maxDistance;
        this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (!this.sensor.hasThreat() || this.mob.hasControllingPassenger() || !this.mob.onGround() || this.mob.isInWater()) {
            return false;
        }
        this.target = this.sensor.getThreat();
        double distSqr = this.mob.distanceToSqr(this.target);
        return !(distSqr < this.minDistanceSqr) && !(distSqr > this.maxDistanceSqr);
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.onGround();
    }

    @Override
    public void start() {
        Vec3 movement = this.mob.getDeltaMovement();
        Vec3 targetDirection = new Vec3(this.target.getX() - this.mob.getX(), 0.0D, this.target.getZ() - this.mob.getZ());
        if (targetDirection.lengthSqr() > 1.0E-4D) {
            targetDirection = targetDirection.normalize().scale(0.4D).add(movement.scale(0.2D));
        }
        this.mob.setDeltaMovement(targetDirection.x, this.leapHeight, targetDirection.z);
    }

    @Override
    public void stop() {
        this.cooldown = LEAP_COOLDOWN_TICKS;
    }
}
