package com.moros.core.config;

public class ToolsConfig {
    public int toolCombatPenalty = 6;
    public DaggerConfig dagger = new DaggerConfig();
    public HammerConfig hammer = new HammerConfig();
    
    public static class DaggerConfig {
        public float animalDamageMultiplier = 1.5F;
    }

    public static class HammerConfig {  
        public float skeletonDamageMultiplier = 1.5F;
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
        return modified;
    }
}
