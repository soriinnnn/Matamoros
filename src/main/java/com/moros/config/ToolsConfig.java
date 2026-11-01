package com.moros.config;

public class ToolsConfig {
    public CombatConfig combat = new CombatConfig();
    public MiningConfig mining = new MiningConfig();

    public static class CombatConfig {
        public int incorrectToolPenalty = 4;
        public float daggerAnimalMultiplier = 1.5F;
        public float hammerSkeletonMultiplier = 1.5F;

        public boolean validate() {
            boolean modified = false;
            if (this.incorrectToolPenalty < 0) {
                this.incorrectToolPenalty = 4;
                modified = true;
            }
            if (this.daggerAnimalMultiplier < 1.0F) {
                this.daggerAnimalMultiplier = 1.5F;
                modified = true;
            }
            if (this.hammerSkeletonMultiplier < 1.0F) {
                this.hammerSkeletonMultiplier = 1.5F;
                modified = true;
            }
            return modified;
        }
    }

    public static class MiningConfig {
        public float globalMiningSpeedMultiplier = 0.05F;
        public float experienceSpeedMultiplierPerLevel = 0.20F;
        public int maxExperienceLevelForBonus = 100;
        public float incorrectHarvestSpeedMultiplier = 0.25F;
        public HardnessWearConfig wear = new HardnessWearConfig();

        public static class HardnessWearConfig {
            public int soft = 1;
            public int standard = 2;
            public int hard = 4;
            public int veryHard = 8;
            public int incorrectToolMultiplier = 2;
            public float softThreshold = 1.0F;
            public float standardThreshold = 2.5F;
            public float hardThreshold = 5.0F;

            public boolean validate() {
                boolean modified = false;
                if (this.soft < 0) {
                    this.soft = 1;
                    modified = true;
                }
                if (this.standard < 0) {
                    this.standard = 2;
                    modified = true;
                }
                if (this.hard < 0) {
                    this.hard = 4;
                    modified = true;
                }
                if (this.veryHard < 0) {
                    this.veryHard = 8;
                    modified = true;
                }
                if (this.incorrectToolMultiplier < 1) {
                    this.incorrectToolMultiplier = 2;
                    modified = true;
                }
                if (this.softThreshold < 0.0F) {
                    this.softThreshold = 1.0F;
                    modified = true;
                }
                if (this.standardThreshold < this.softThreshold) {
                    this.standardThreshold = 2.5F;
                    modified = true;
                }
                if (this.hardThreshold < this.standardThreshold) {
                    this.hardThreshold = 5.0F;
                    modified = true;
                }
                return modified;
            }
        }

        public boolean validate() {
            boolean modified = false;
            if (this.globalMiningSpeedMultiplier <= 0.0F) {
                this.globalMiningSpeedMultiplier = 0.05F;
                modified = true;
            }
            if (this.experienceSpeedMultiplierPerLevel < 0.0F) {
                this.experienceSpeedMultiplierPerLevel = 0.20F;
                modified = true;
            }
            if (this.maxExperienceLevelForBonus < 0) {
                this.maxExperienceLevelForBonus = 100;
                modified = true;
            }
            if (this.incorrectHarvestSpeedMultiplier < 0.0F || this.incorrectHarvestSpeedMultiplier > 1.0F) {
                this.incorrectHarvestSpeedMultiplier = 0.25F;
                modified = true;
            }
            if (this.wear == null) {
                this.wear = new HardnessWearConfig();
                modified = true;
            }
            modified |= this.wear.validate();
            return modified;
        }
    }

    public boolean validate() {
        boolean modified = false;
        if (this.combat == null) {
            this.combat = new CombatConfig();
            modified = true;
        }
        modified |= this.combat.validate();
        if (this.mining == null) {
            this.mining = new MiningConfig();
            modified = true;
        }
        modified |= this.mining.validate();
        return modified;
    }
}
