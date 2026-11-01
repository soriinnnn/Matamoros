package com.moros.config;

public class ToolsConfig {
    public int toolCombatPenalty = 4;
    public DaggerConfig dagger = new DaggerConfig();
    public HammerConfig hammer = new HammerConfig();
    public MiningConfig mining = new MiningConfig();
    
    public static class DaggerConfig {
        public float animalDamageMultiplier = 1.5F;
    }

    public static class HammerConfig {  
        public float skeletonDamageMultiplier = 1.5F;
    }

    public static class MiningConfig {
        public float incorrectHarvestSpeedMultiplier = 0.10F;
    }

    public boolean validate() {
        boolean modified = false;
        if (this.dagger == null) {
            this.dagger = new DaggerConfig();
            modified = true;
        }
        if (this.hammer == null) {
            this.hammer = new HammerConfig();
            modified = true;
        }
        if (this.mining == null) {
            this.mining = new MiningConfig();
            modified = true;
        }
        return modified;
    }
}
