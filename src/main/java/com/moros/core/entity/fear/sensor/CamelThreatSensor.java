package com.moros.core.entity.fear.sensor;

import com.google.common.collect.ImmutableSet;
import com.moros.core.config.ModConfig;
import com.moros.core.entity.fear.FearHelper;
import com.moros.core.entity.tame.TameHelper;

import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.animal.camel.Camel;
import org.jetbrains.annotations.NotNull;

public class CamelThreatSensor extends Sensor<Camel> {
    private static final int SCAN_INTERVAL_TICKS = 10;
    private int lastHandledHurtTime = 0;
    private int lostSightTicks = 0;

    public CamelThreatSensor() {
        super(SCAN_INTERVAL_TICKS);
    }

    @Override @NotNull
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.AVOID_TARGET);
    }

    @Override
    protected void doTick(ServerLevel level, Camel mob) {
        if (TameHelper.isTamed(mob)) {
            if (FearHelper.isAfraid(mob)) {
                clearFearTarget(mob);
            }
            return;
        }
        if (FearHelper.wasAttackedSince(mob, this.lastHandledHurtTime)) {
            this.lastHandledHurtTime = mob.getLastHurtByMobTimestamp();
            LivingEntity attacker = mob.getLastHurtByMob();
            if (FearHelper.shouldFearAttacker(mob, attacker)) {
                updateFearTarget(mob, attacker);
                return;
            }
        }
        if (!FearHelper.isAfraid(mob)) {
            LivingEntity threat = ThreatHelper.findNearbyThreat(mob);
            if (threat != null) {
                updateFearTarget(mob, threat);
            }
            return;
        }
        LivingEntity threat = mob.getBrain().getMemory(MemoryModuleType.AVOID_TARGET).orElse(null);
        if (!ThreatHelper.validateThreat(mob, threat) || hasLostSight(mob, threat)) {
            clearFearTarget(mob);
        }
    }

    private void updateFearTarget(Camel mob, LivingEntity target) {
        this.lostSightTicks = 0;
        FearHelper.setCurrentFear(mob, FearHelper.getFearTypeOf(target));
        mob.getBrain().setMemory(MemoryModuleType.AVOID_TARGET, target);
    }

    private void clearFearTarget(Camel mob) {
        FearHelper.clearCurrentFear(mob);
        mob.getBrain().eraseMemory(MemoryModuleType.AVOID_TARGET);
    }

    private boolean hasLostSight(Camel mob, LivingEntity threat) {
        boolean hasLineOfSight = mob.getSensing().hasLineOfSight(threat);
        this.lostSightTicks = hasLineOfSight ? 0 : this.lostSightTicks + SCAN_INTERVAL_TICKS;
        return this.lostSightTicks >= ModConfig.get().fear.general.lostSightTicks;
    }
}
