package com.moros.world;

import net.minecraft.util.Mth;

public final class TimeHelper {
    public static final long TICKS_PER_DAY = 24000L;
    
    public static final long NOON_TICK = 6000L;
    public static final long MIDNIGHT_TICK = 18000L;
    public static final long SUNRISE_TICK = 23000L;
    
    public static final long DAY_START_TICK = 0L;
    public static final long DAY_END_TICK = 12000L;
    public static final long DUSK_START_TICK = 12000L;
    public static final long DUSK_END_TICK = 13000L;
    public static final long NIGHT_START_TICK = 13000L;
    public static final long NIGHT_END_TICK = 23000L;
    public static final long DAWN_START_TICK = 23000L;
    public static final long DAWN_END_TICK = 24000L;
    
    private TimeHelper() {}

    public static long getDay(long dayTime) {
        return dayTime / TICKS_PER_DAY;
    }
    
    public static long getTimeOfDay(long dayTime) {
        return Math.floorMod(dayTime, TICKS_PER_DAY);
    }

    public static boolean isDay(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        return timeOfDay >= DAY_START_TICK && timeOfDay <= DAY_END_TICK;
    }
    
    public static boolean isNight(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        return timeOfDay >= NIGHT_START_TICK && timeOfDay <= NIGHT_END_TICK;
    }
    
    public static boolean isDusk(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        return timeOfDay >= DUSK_START_TICK && timeOfDay <= DUSK_END_TICK;
    }

    public static boolean isDawn(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        return timeOfDay >= DAWN_START_TICK && timeOfDay <= DAWN_END_TICK;
    }

    public static long getTicksUntilDay(long dayTime) {
        if (isDay(dayTime)) {
            return 0L;
        }
        long timeOfDay = getTimeOfDay(dayTime);
        return (TICKS_PER_DAY - timeOfDay + DAY_START_TICK) % TICKS_PER_DAY;
    }

    public static long getTicksUntilNight(long dayTime) {
        if (isNight(dayTime)) {
            return 0L;
        }
        long timeOfDay = getTimeOfDay(dayTime);
        return (TICKS_PER_DAY - timeOfDay + NIGHT_START_TICK) % TICKS_PER_DAY;
    }

    public static long getRemainingDayTicks(long dayTime) {
        if (!isDay(dayTime)) {
            return 0L;
        }
        return DAY_END_TICK - getTimeOfDay(dayTime);
    }
    
    public static long getRemainingNightTicks(long dayTime) {
        if (!isNight(dayTime)) {
            return 0L;
        }
        return NIGHT_END_TICK - getTimeOfDay(dayTime);
    }

    public static float getNightFactor(long dayTime, float partialTicks) {
        float time = getTimeOfDay(dayTime) + partialTicks;
        float fadeIn = Mth.clamp((time - DUSK_START_TICK) / (DUSK_END_TICK - DUSK_START_TICK), 0.0F, 1.0F);
        float fadeOut = Mth.clamp((DAWN_END_TICK - time) / (DAWN_END_TICK - DAWN_START_TICK), 0.0F, 1.0F);
        return Math.min(fadeIn, fadeOut);
    }

    public static int secondsToTicks(int seconds) {
        return seconds * 20;
    }

    public static int minutesToTicks(int minutes) {
        return minutes * 1200;
    }
}
