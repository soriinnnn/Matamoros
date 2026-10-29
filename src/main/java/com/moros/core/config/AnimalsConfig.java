package com.moros.core.config;

public class AnimalsConfig {
    public MilkConfig milk = new MilkConfig();

    public static class MilkConfig {
        public int cowCooldownTicks = 24000;
        public int goatCooldownTicks = 24000;
        public int sheepCooldownTicks = 48000;
    }

    public boolean validate() {
        boolean modified = false;
        if (this.milk == null) {
            this.milk = new MilkConfig();
            modified = true;
        }
        return modified;
    }
}
