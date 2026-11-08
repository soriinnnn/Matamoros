package com.moros.config;

public class TraitsConfig {
    public Leather leather = new Leather();
    public Silver silver = new Silver();
    public Mithril mithril = new Mithril();
    public Adamantium adamantium = new Adamantium();

    public static class Leather {
        public int requiredPieces = 1;
    }

    public static class Silver {
        public double attackSpeedThreshold = 3.0D;
        public float fastToolDamageMultiplier = 1.25F;
        public float slowToolDamageMultiplier = 1.50F;
        public int fastToolRegenTicks = 50;
        public int slowToolRegenTicks = 100;
    }
    
    public static class Mithril {
        public float regenIntervalMultiplier = 0.5f;
    }

    public static class Adamantium {
        public int hoeCooldownTicks = 400;
        public int hoeSpeedDurationTicks = 400;
    }
}
