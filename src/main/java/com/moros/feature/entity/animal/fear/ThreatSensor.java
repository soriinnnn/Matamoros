package com.moros.feature.entity.animal.fear;

import net.minecraft.world.entity.LivingEntity;

public interface ThreatSensor {
    LivingEntity getThreat();
    boolean hasThreat();
}
