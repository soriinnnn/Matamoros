package com.moros.animal.ai.sensor;

import net.minecraft.world.entity.LivingEntity;

public interface ThreatSensor {
    LivingEntity getThreat();
    boolean hasThreat();
}
