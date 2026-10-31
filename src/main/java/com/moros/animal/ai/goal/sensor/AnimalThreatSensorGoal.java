package com.moros.animal.ai.goal.sensor;

import com.moros.animal.ai.ThreatDetector;
import com.moros.animal.ai.ThreatSensor;
import com.moros.config.ModConfig;
import com.moros.animal.fear.FearHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;

public class AnimalThreatSensorGoal extends SensorGoal<PathfinderMob> implements ThreatSensor
{
    private static final int SCAN_INTERVAL_TICKS = 10;

    protected LivingEntity threat;
    private int lastHandledHurtTime = 0;
    private int lostSightTicks = 0;

    public AnimalThreatSensorGoal(PathfinderMob mob) {
        super(mob);
    }

    @Override
    protected void doTick() {
        if (FearHandler.wasAttackedSince(this.mob, this.lastHandledHurtTime)) {
            this.lastHandledHurtTime = this.mob.getLastHurtByMobTimestamp();
            LivingEntity attacker = this.mob.getLastHurtByMob();
            if (FearHandler.shouldFearAttacker(this.mob, attacker)) {
                updateFearTarget(attacker);
                return;
            }
        }
        if (!FearHandler.isAfraid(this.mob)) {
            LivingEntity threat = ThreatDetector.findNearbyThreat(this.mob);
            if (threat != null) {
                updateFearTarget(threat);
            }
            return;
        }
        if (!ThreatDetector.validateThreat(this.mob, this.threat) || hasLostSight()) {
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
        FearHandler.setCurrentFear(this.mob, FearHandler.getFearTypeOf(target));
    }

    private void clearFearTarget() {
        this.threat = null;
        FearHandler.clearCurrentFear(this.mob);
    }

    private boolean hasLostSight() {
        boolean hasLineOfSight = this.mob.getSensing().hasLineOfSight(this.threat);
        this.lostSightTicks = hasLineOfSight ? 0 : this.lostSightTicks + SCAN_INTERVAL_TICKS;
        return this.lostSightTicks >= ModConfig.get().fear.general.lostSightTicks;
    }
}
