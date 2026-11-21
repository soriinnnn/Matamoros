package com.moros.feature.entity.animal.fear;

import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;

public record FearProfile(Supplier<Float> detectionDistance, Supplier<Float> sneakDetectionDistance, Supplier<Float> fleeSpeedModifier, Set<FearType> fears, Set<EntityType<?>> specificFears) {
    public static final float DEFAULT_DETECTION_DISTANCE = 16.0F;
    public static final float DEFAULT_SNEAK_DETECTION_DISTANCE = 8.0F;
    public static final float DEFAULT_FLEE_SPEED_MODIFIER = 1.8F;
    public static final Set<FearType> DEFAULT_FEARS = Set.of(FearType.PLAYER);
    public static final Set<FearType> PREY_FEARS = Set.of(FearType.PLAYER, FearType.MONSTER, FearType.PREDATOR);

    public FearProfile {
        detectionDistance = detectionDistance != null ? detectionDistance : () -> DEFAULT_DETECTION_DISTANCE;
        sneakDetectionDistance = sneakDetectionDistance != null ? sneakDetectionDistance : () -> DEFAULT_SNEAK_DETECTION_DISTANCE;
        fleeSpeedModifier = fleeSpeedModifier != null ? fleeSpeedModifier : () -> DEFAULT_FLEE_SPEED_MODIFIER;
        fears = fears != null ? fears : DEFAULT_FEARS;
        specificFears = specificFears != null ? specificFears : Set.of();
    }

    public float getDetectionDistance() {
        return this.detectionDistance.get();
    }

    public float getSneakDetectionDistance() {
        return this.sneakDetectionDistance.get();
    }

    public float getFleeSpeedModifier() {
        return this.fleeSpeedModifier.get();
    }

    public Set<FearType> getFears() {
        return this.fears;
    }

    public Set<EntityType<?>> getSpecificFears() {
        return this.specificFears;
    }
}
