package com.moros.core.entity.fear.sensor;

import net.minecraft.world.entity.LivingEntity;

public interface ThreatSensor {
    LivingEntity getThreat();
    boolean hasThreat();
}
