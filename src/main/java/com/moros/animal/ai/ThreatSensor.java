package com.moros.animal.ai;

import net.minecraft.world.entity.LivingEntity;

public interface ThreatSensor {
    LivingEntity getThreat();
    boolean hasThreat();
}
