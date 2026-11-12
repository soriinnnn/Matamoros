package com.moros.world;

import net.minecraft.util.Mth;

public final class TimeHelper {
    public static final long TICKS_PER_DAY = 24000L;
    public static final long SUNRISE_TICK = 0L;
    public static final long MIDDAY_TICK = 6000L;
    public static final long MIDNIGHT_TICK = 18000L;
    public static final long DAWN_START_TICK = 22500L;
    public static final long DUSK_START_TICK = 12000L;
    public static final long NIGHT_START_TICK = 12500L;
    public static final long NIGHT_END_TICK = 23000L;

    private TimeHelper() {}

    public static long getDay(long dayTime) {
        return dayTime / TICKS_PER_DAY;
    }
    
    public static long getTimeOfDay(long dayTime) {
        return Math.floorMod(dayTime, TICKS_PER_DAY);
    }

    public static boolean isDay(long dayTime) {
        return !isNight(dayTime);
    }
    
    public static boolean isNight(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        return timeOfDay >= NIGHT_START_TICK && timeOfDay <= NIGHT_END_TICK;
    }
    
    public static boolean isDusk(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        return timeOfDay >= DUSK_START_TICK && timeOfDay < NIGHT_START_TICK;
    }

    public static boolean isDawn(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        return timeOfDay >= DAWN_START_TICK && timeOfDay <= NIGHT_END_TICK;
    }

    public static long getTicksUntilNight(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        if (timeOfDay < NIGHT_START_TICK) {
            return NIGHT_START_TICK - timeOfDay;
        }
        return TICKS_PER_DAY - timeOfDay + NIGHT_START_TICK;
    }

    public static long getTicksUntilDay(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        if (isNight(dayTime)) {
            return NIGHT_END_TICK - timeOfDay;
        }
        return 0L;
    }

    public static long getRemainingDayTicks(long dayTime) {
        return TICKS_PER_DAY - getTimeOfDay(dayTime);
    }

    public static float getNightFactor(long dayTime, float partialTicks) {
        float time = getTimeOfDay(dayTime) + partialTicks;
        float fadeIn = Mth.clamp((time - DUSK_START_TICK) / (NIGHT_START_TICK - DUSK_START_TICK), 0.0F, 1.0F);
        float fadeOut = Mth.clamp((NIGHT_END_TICK - time) / (NIGHT_END_TICK - DAWN_START_TICK), 0.0F, 1.0F);
        return Math.min(fadeIn, fadeOut);
    }

    public static int secondsToTicks(int seconds) {
        return seconds * 20;
    }

    public static int minutesToTicks(int minutes) {
        return minutes * 1200;
    }
}
