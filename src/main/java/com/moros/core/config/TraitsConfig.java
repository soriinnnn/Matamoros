package com.moros.core.config;

public class TraitsConfig {
    public LeatherConfig leather = new LeatherConfig();
    public SilverConfig silver = new SilverConfig();
    public AdamantiumConfig adamantium = new AdamantiumConfig();

    public static class LeatherConfig {
        public int requiredPieces = 1;
    }

    public static class SilverConfig {
        public double attackSpeedThreshold = 3.0D;
        public float fastToolDamageMultiplier = 1.25F;
        public float slowToolDamageMultiplier = 1.50F;
        public int fastToolRegenTicks = 50;
        public int slowToolRegenTicks = 100;
    }

    public static class AdamantiumConfig {
        public int hoeCooldownTicks = 400;
        public int hoeSpeedDurationTicks = 400;
    }

    public boolean validate() {
        boolean modified = false;
        if (this.leather == null) {
            this.leather = new LeatherConfig();
            modified = true;
        }
        if (this.silver == null) {
            this.silver = new SilverConfig();
            modified = true;
        }
        if (this.adamantium == null) {
            this.adamantium = new AdamantiumConfig();
            modified = true;
        }
        return modified;
    }
}
