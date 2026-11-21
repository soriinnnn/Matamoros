package com.moros.config;

public class ToolsConfig {
    public Combat combat = new Combat();
    public Mining mining = new Mining();

    public static class Combat {
        public float globalDamageMultiplier = 1.0F;
        public float baseDamageMultiplier = 1.0F;
        public float earlyDamageBonusPerLevel = 0.025F;
        public int earlyDamageBonusMaxLevel = 10;
        public float lateDamageBonusPerLevel = 0.01875F;
        public int maxExperienceLevelForBonus = 50;
        public float daggerAnimalMultiplier = 1.5F;
        public float hammerSkeletonMultiplier = 1.5F;
        public int incorrectToolDurabilityPenalty = 8;
    }

    public static class Mining {
        public float globalSpeedMultiplier = 1.0F;
        public float baseSpeedMultiplier = 0.05F;
        public float earlySpeedBonusPerLevel = 0.006F;
        public int earlySpeedBonusMaxLevel = 35;
        public float lateSpeedBonusPerLevel = 0.01215F;
        public int maxExperienceLevelForBonus = 100;
        public float hammerSpeedMultiplier = 0.75F;
        public float incorrectHarvestSpeedMultiplier = 0.25F;
        public HardnessWear wear = new HardnessWear();
        public AutoMining autoMining = new AutoMining();
    }

    public static class HardnessWear {
        public int soft = 1;
        public int standard = 2;
        public int hard = 4;
        public int veryHard = 8;
        public int incorrectToolMultiplier = 2;
        public float softThreshold = 1.0F;
        public float standardThreshold = 2.5F;
        public float hardThreshold = 5.0F;
    }

    public static class AutoMining {
        public boolean enabled = true;
        public int activationHoldTicks = 20;
        public int idleTimeoutTicks = 200;
        public boolean cancelOnDamage = true;
    }
}
