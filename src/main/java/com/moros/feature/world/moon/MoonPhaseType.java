package com.moros.feature.world.moon;

public enum MoonPhaseType {
    FULL_MOON,
    WANING_GIBBOUS,
    LAST_QUARTER,
    WANING_CRESCENT,
    NEW_MOON,
    WAXING_CRESCENT,
    FIRST_QUARTER,
    WAXING_GIBBOUS,
    BLOOD_MOON,
    BLUE_MOON,
    HARVEST_MOON,
    HALO_MOON;

    public boolean isFull() {
        return this == FULL_MOON || isSpecial();
    }
    
    public boolean isSpecial() {
        return this == BLOOD_MOON || this == BLUE_MOON || this == HARVEST_MOON || this == HALO_MOON;
    }
}
