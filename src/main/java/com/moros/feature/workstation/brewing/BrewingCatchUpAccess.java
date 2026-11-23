package com.moros.feature.workstation.brewing;

public interface BrewingCatchUpAccess {
    int matamoros$getBrewTime();
    int matamoros$getFuel();
    boolean matamoros$isBrewing();
    int matamoros$fastForward(int ticks);
}
