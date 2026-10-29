package com.moros.core.entity.fear.sensor;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.fear.FearHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;

public class AnimalThreatSensorGoal extends SensorGoal<PathfinderMob> implements ThreatSensor {
    private static final int SCAN_INTERVAL_TICKS = 10;

    protected LivingEntity threat;
    private int lastHandledHurtTime = 0;
    private int lostSightTicks = 0;

    public AnimalThreatSensorGoal(PathfinderMob mob) {
        super(mob);
    }

    @Override
    protected void doTick() {
        if (FearHelper.wasAttackedSince(this.mob, this.lastHandledHurtTime)) {
            this.lastHandledHurtTime = this.mob.getLastHurtByMobTimestamp();
            LivingEntity attacker = this.mob.getLastHurtByMob();
            if (FearHelper.shouldFearAttacker(this.mob, attacker)) {
                updateFearTarget(attacker);
                return;
            }
        }
        if (!FearHelper.isAfraid(this.mob)) {
            LivingEntity threat = ThreatHelper.findNearbyThreat(this.mob);
            if (threat != null) {
                updateFearTarget(threat);
            }
            return;
        }
        if (!ThreatHelper.validateThreat(this.mob, this.threat) || hasLostSight()) {
            clearFearTarget();
        }
    }

    @Override
    public boolean hasThreat() {
        return this.threat != null;
    }

    @Override
    public LivingEntity getThreat() {
        return this.threat;
    }

    private void updateFearTarget(LivingEntity target) {
        this.lostSightTicks = 0;
        this.threat = target;
        FearHelper.setCurrentFear(this.mob, FearHelper.getFearTypeOf(target));
    }

    private void clearFearTarget() {
        this.threat = null;
        FearHelper.clearCurrentFear(this.mob);
    }

    private boolean hasLostSight() {
        boolean hasLineOfSight = this.mob.getSensing().hasLineOfSight(this.threat);
        this.lostSightTicks = hasLineOfSight ? 0 : this.lostSightTicks + SCAN_INTERVAL_TICKS;
        return this.lostSightTicks >= ModConfig.get().fear.general.lostSightTicks;
    }
}
