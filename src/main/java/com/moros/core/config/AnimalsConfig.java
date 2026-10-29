package com.moros.core.config;

public class AnimalsConfig {
    public MilkConfig milk = new MilkConfig();
    public ManureConfig manure = new ManureConfig();
    public ChickenConfig chicken = new ChickenConfig();

    public static class MilkConfig {
        public int cowCooldownTicks = 24000;
        public int goatCooldownTicks = 24000;
        public int sheepCooldownTicks = 48000;
    }

    public static class ManureConfig {
        public int minIntervalTicks = 6000;
        public int maxIntervalTicks = 12000;
    }

    public static class ChickenConfig {
        public int minFeatherIntervalTicks = 6000;
        public int maxFeatherIntervalTicks = 12000;
    }

    public boolean validate() {
        boolean modified = false;
        if (this.milk == null) {
            this.milk = new MilkConfig();
            modified = true;
        }
        if (this.manure == null) {
            this.manure = new ManureConfig();
            modified = true;
        }
        if (this.chicken == null) {
            this.chicken = new ChickenConfig();
            modified = true;
        }
        return modified;
    }
}
