package com.moros.feature.animal.fear;

import java.util.Set;
import java.util.function.Supplier;

public record AnimalFearProfile(
    Supplier<Float> detectionDistance,
    Supplier<Float> sneakDetectionDistance,
    Supplier<Float> fleeSpeedModifier,
    Set<FearType> fears
) {
    public float getDetectionDistance() {
        return this.detectionDistance != null ? this.detectionDistance.get() : 16.0F;
    }

    public float getSneakDetectionDistance() {
        return this.sneakDetectionDistance != null ? this.sneakDetectionDistance.get() : 8.0F;
    }

    public float getFleeSpeedModifier() {
        return this.fleeSpeedModifier != null ? this.fleeSpeedModifier.get() : 1.8F;
    }

    public Set<FearType> getFears() {
        return this.fears != null ? this.fears : AnimalFearProfiles.DEFAULT_FEARS;
    }
}
