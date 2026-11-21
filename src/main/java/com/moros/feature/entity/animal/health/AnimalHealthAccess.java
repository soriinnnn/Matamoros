package com.moros.feature.entity.animal.health;

public interface AnimalHealthAccess {
    AnimalHealthState matamoros$getHealthState();
    boolean matamoros$isIll();
    void matamoros$setIll(boolean ill);
}
