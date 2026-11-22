package com.moros.config;

public class PlayerConfig {
    public Scaling scaling = new Scaling();
    public Hunger hunger = new Hunger();
    public Regen regen = new Regen();
    public Sleep sleep = new Sleep();
    public Environment environment = new Environment();
    public Death death = new Death();
    public Nutrition nutrition = new Nutrition();

    public static class Scaling {
        public float baseMaxHealthAndFood = 6.0F;
        public float pointsPerTier = 2.0F;
        public int levelsPerTier = 5;
        public int maxScalingLevel = 35;
    }

    public static class Hunger {
        public float minFoodToSprint = 2.0F;
        public float exhaustionMultiplier = 3.0F;
    }

    public static class Regen {
        public int intervalTicks = 960;
        public float exhaustionCost = 6.0F;
        public float healAmount = 1.0F;
    }

    public static class Sleep {
        public boolean whiteBedsDoNotSetSpawn = false;
        public boolean restorationEnabled = true;
        public boolean preservesWeather = true;
        public int wakeUpTime = 23000;
        public int minSleepTime = 15500;
        public int maxSleepTime = 22000;
        public int fullSleepTicks = 7000;
        public int partialSleepTicks = 4000;
    }

    public static class Environment {
        public boolean rainMiningFatigue = true;
        public float rainExhaustionDrain = 0.0005F;
    }

    public static class Death {
        public float dragonMaxArmor = 40.0F;
        public float dragonArmorPerDeath = 0.8F;
        public int dragonHealthScalingStartDeaths = 50;
        public float dragonExtraHealthPerDeath = 2.0F;
        public int endermanAggroThresholdDeaths = 30;
        public int minLevelToKeepInventory = 5;
        public int xpLevelLossThreshold = 35;
        public int xpLevelLossAmount = 5;
        public boolean respawnBuffEnabled = true;
        public int respawnBuffDurationTicks = 1200;
        public int respawnDelaySeconds = 5;
    }

    public static class Nutrition {
        public Phytonutrients phytonutrients = new Phytonutrients();
        public Quality quality = new Quality();
        public Malnutrition malnutrition = new Malnutrition();
        public Sugar sugar = new Sugar();

        public static class Phytonutrients {
            public int max = 192000;
            public int defaultTicks = 6000;
            public int berryTicks = 1500;
            public int fruitTicks = 3000;
            public int vegetableTicks = 6000;
            public int mealTicks = 12000;
            public int saladTicks = 24000;
            public int soupTicks = 24000;
            public int harmfulPenaltyTicks = 12000;
        }

        public static class Quality {
            public float lowMultiplier = 0.5F;
            public float highMultiplier = 2.0F;
        }

        public static class Malnutrition {
            public int threshold = 6000;
            public float baseExhaustion = 0.001F;
            public float sprintExhaustion = 0.002F;
            public float regenIntervalFactor = 4.0F;
        }

        public static class Sugar {
            public int max = 96000;
            public int defaultTicks = 2400;
            public int berrySugarTicks = 600;
            public int fruitSugarTicks = 1200;
            public int sweetTicks = 2400;
            public float highMultiplier = 3.0F;
            public int[] diabetesStageThresholds = {48000, 60000, 72000, 84000};
        }
    }
}
