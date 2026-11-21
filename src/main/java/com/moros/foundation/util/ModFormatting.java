package com.moros.foundation.util;

public final class ModFormatting {
    private ModFormatting() {}

    public static String formatNumber(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}
