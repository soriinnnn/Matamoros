package com.moros.config;

public class ToolsConfig {
    public CombatConfig combat = new CombatConfig();
    public MiningConfig mining = new MiningConfig();
    public ReachConfig reach = new ReachConfig();

    public static class CombatConfig {
        public int incorrectToolPenalty = 4;
        public float daggerAnimalMultiplier = 1.5F;
        public float hammerSkeletonMultiplier = 1.5F;
    }

    public static class MiningConfig {
        public float globalMiningSpeedMultiplier = 0.05F;
        public float hammerMiningSpeedMultiplier = 0.75F;
        public float experienceSpeedMultiplierPerLevel = 0.125F;
        public int maxExperienceLevelForBonus = 160;
        public float incorrectHarvestSpeedMultiplier = 0.25F;
        public HardnessWearConfig wear = new HardnessWearConfig();
    }

    public static class HardnessWearConfig {
        public int soft = 1;
        public int standard = 2;
        public int hard = 4;
        public int veryHard = 8;
        public int incorrectToolMultiplier = 2;
        public float softThreshold = 1.0F;
        public float standardThreshold = 2.5F;
        public float hardThreshold = 5.0F;
    }

    public static class ReachConfig {
        public double playerBaseEntityReach = 1.75D;
        public double playerBaseBlockReach = 2.25D;
        public double stickEntityReachBonus = 0.5D;
        public double daggerEntityReachBonus = 0.5D;
        public double toolsEntityReachBonus = 0.75D;
        public double swordEntityReachBonus = 1.0D;
        public double tridentEntityReachBonus = 1.25D;
        public double sneakLookingDownEntityReachBonus = 0.5D;
        public double sneakLookingDownBlockReachBonus = 0.5D;
    }
}
