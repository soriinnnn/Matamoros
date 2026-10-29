package com.moros.core.entity.fear;

import java.util.Set;

public interface FearAccess {
    Set<FearType> DEFAULT_FEARS = Set.of(FearType.PLAYER);
    Set<FearType> PREY_FEARS = Set.of(FearType.PLAYER, FearType.MONSTER, FearType.PREDATOR);

    FearType matamoros$getCurrentFear();
    void matamoros$setCurrentFear(FearType type);

    default Set<FearType> matamoros$getFears() {
        return DEFAULT_FEARS;
    }

    default float matamoros$getFleeSpeedModifier() {
        return 1.8F;
    }

    default float matamoros$getDetectionDistance() {
        return 16.0F;
    }

    default float matamoros$getSneakDetectionDistance() {
        return 8.0F;
    }
}
