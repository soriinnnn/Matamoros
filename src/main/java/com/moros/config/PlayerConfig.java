package com.moros.config;

public class PlayerConfig {
    public Scaling scaling = new Scaling();
    public Hunger hunger = new Hunger();
    public Regen regen = new Regen();
    public Sleep sleep = new Sleep();
    public Environment environment = new Environment();
    public Death death = new Death();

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
    }
}
