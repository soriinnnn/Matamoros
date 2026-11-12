package com.moros.world.moon;

import com.moros.config.ModConfig;
import com.moros.config.MoonConfig;

public final class MoonCycleCalculator {
    public static final long TICKS_PER_DAY = 24000L;
    
    private static final int MOON_CYCLE_DAYS = 8;
    private static final int NEW_MOON_OFFSET = MOON_CYCLE_DAYS / 2;
        
    private MoonCycleCalculator() {}

    public static MoonPhaseType calculate(long dayTime) {
        long day = dayTime / TICKS_PER_DAY;
        long dayInCycle = day % MOON_CYCLE_DAYS;
        
        if (dayInCycle == 0) {
            return calculateFullMoonVariant(day);
        }
        if (dayInCycle == NEW_MOON_OFFSET) {
            return MoonPhaseType.NEW_MOON;
        }
        return MoonPhaseType.NORMAL;
    }
    
    private static MoonPhaseType calculateFullMoonVariant(long day) {
        MoonConfig config = ModConfig.get().moon;

        long harvestDay = day + config.harvest.dayOffset;
        boolean blood = day % config.blood.dayInterval == 0;
        boolean blue = blood && day % config.blue.dayInterval == 0;
        boolean harvest = harvestDay % config.harvest.dayInterval == 0;
        boolean halo = harvest && harvestDay % config.halo.dayInterval == 0;
        
        if (blue) {
            return MoonPhaseType.BLUE_MOON;
        }
        if (blood) {
            return MoonPhaseType.BLOOD_MOON;
        }
        if (halo) {
            return MoonPhaseType.HALO_MOON;
        }
        if (harvest) {
            return MoonPhaseType.HARVEST_MOON;
        }
        return MoonPhaseType.FULL_MOON;
    }
}
