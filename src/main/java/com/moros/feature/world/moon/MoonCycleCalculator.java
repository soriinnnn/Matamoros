package com.moros.feature.world.moon;

import com.moros.config.ModConfig;
import com.moros.config.MoonConfig;
import com.moros.feature.world.TimeHelper;

public final class MoonCycleCalculator {
    private static final int MOON_CYCLE_DAYS = 8;
        
    private MoonCycleCalculator() {}

    public static MoonPhaseType calculate(long dayTime) {
        long day = TimeHelper.getDay(dayTime);
        int dayCycle = (int) (day % MOON_CYCLE_DAYS);
        return switch (dayCycle) {
            case 0 -> calculateFullMoonVariant(day);
            case 1 -> MoonPhaseType.WANING_GIBBOUS;
            case 2 -> MoonPhaseType.LAST_QUARTER;
            case 3 -> MoonPhaseType.WANING_CRESCENT;
            case 4 -> MoonPhaseType.NEW_MOON;
            case 5 -> MoonPhaseType.WAXING_CRESCENT;
            case 6 -> MoonPhaseType.FIRST_QUARTER;
            case 7 -> MoonPhaseType.WAXING_GIBBOUS;
            default -> MoonPhaseType.FULL_MOON;
        };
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
