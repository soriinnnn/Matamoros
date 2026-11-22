package com.moros.feature.world;

import net.minecraft.util.Mth;

public final class TimeHelper {
    public static final long TICKS_PER_DAY = 24000L;
    public static final int TICKS_PER_MINUTE = 1200;
    public static final int TICKS_PER_SECOND = 20;
    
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
    
    public static long getCalendarDay(long dayTime) {
        return (dayTime + 6000L) / TICKS_PER_DAY;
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
        double dayFraction = Mth.frac((dayTime + (double) partialTicks) / TICKS_PER_DAY - 0.25D);
        double eased = 0.5D - Math.cos(dayFraction * Math.PI) / 2.0D;
        float skyAngle = (float) (dayFraction * 2.0D + eased) / 3.0F;
        float brightness = Mth.cos(skyAngle * Mth.TWO_PI) * 2.0F + 0.5F;
        return 1.0F - Mth.clamp(brightness, 0.0F, 1.0F);
    }

    public static int ticksToMinutes(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        return (int) ((timeOfDay % 1000L) * 60L / 1000L);
    }

    public static int ticksToHours(long dayTime) {
        long timeOfDay = getTimeOfDay(dayTime);
        return (int) ((timeOfDay / 1000L + 6L) % 24L);
    }

    public static int secondsToTicks(int seconds) {
        return seconds * TICKS_PER_SECOND;
    }

    public static int minutesToTicks(int minutes) {
        return minutes * TICKS_PER_MINUTE;
    }

    public static long daysToTicks(int days) {
        return days * TICKS_PER_DAY;
    }
}
