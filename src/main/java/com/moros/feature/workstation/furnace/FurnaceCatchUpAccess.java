package com.moros.feature.workstation.furnace;

public interface FurnaceCatchUpAccess {
    boolean matamoros$isLit();
    int matamoros$getLitTime();
    int matamoros$getCookingProgress();
    int matamoros$getCookingTotalTime();
    int matamoros$fastForward(int ticks);
}
