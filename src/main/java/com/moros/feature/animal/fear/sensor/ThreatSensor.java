package com.moros.feature.animal.fear.sensor;

import net.minecraft.world.entity.LivingEntity;

public interface ThreatSensor {
    LivingEntity getThreat();
    boolean hasThreat();
}
