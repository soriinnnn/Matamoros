package com.moros.config;

public class AnimalsConfig {
    public MilkConfig milk = new MilkConfig();
    public ManureConfig manure = new ManureConfig();
    public ChickenConfig chicken = new ChickenConfig();
    public AnimalStatsConfig stats = new AnimalStatsConfig();
    public WelfareConfig welfare = new WelfareConfig();

    public static class MilkConfig {
        public int cowCooldownTicks = 24000;
        public int goatCooldownTicks = 24000;
        public int sheepCooldownTicks = 48000;
    }

    public static class ManureConfig {
        public int minIntervalTicks = 12000;
        public int maxIntervalTicks = 24000;
    }

    public static class ChickenConfig {
        public int minFeatherIntervalTicks = 6000;
        public int maxFeatherIntervalTicks = 12000;
    }

    public static class WelfareConfig {
        public int scanIntervalTicks = 6000;
        public int maxLackTolerance = 3;
        public int scanRadius = 12;
    }

    public static class AnimalStatsConfig {
        public double cowHealth = 20.0D;
        public double sheepHealth = 16.0D;
        public double sheepWoolArmor = 4.0D;
        public double pigHealth = 20.0D;
        public double goatHealth = 16.0D;
        public double goatAttackDamage = 4.0D;
        public double rabbitHealth = 4.0D;
        public float llamaSpitDamage = 3.0F;
        public double horseMinHealth = 20.0D;
        public double horseMaxHealth = 40.0D;
        public double donkeyMinHealth = 20.0D;
        public double donkeyMaxHealth = 35.0D;
        public double polarBearHealth = 60.0D;
        public double polarBearAttackDamage = 8.0D;
        public double polarBearKnockbackResistance = 0.5D;
        public double snifferHealth = 60.0D;
        public double pandaHealth = 40.0D;
        public double foxHealth = 20.0D;
        public double armadilloHealth = 16.0D;
        public double armadilloArmor = 8.0D;
        public double camelHealth = 40.0D;
        public double turtleHealth = 30.0D;
        public double turtleArmor = 10.0D;
        public double dolphinHealth = 16.0D;
        public double wolfHealth = 20.0D;
        public double wolfAttackDamage = 6.0D;
        public double wolfKnockbackResistance = 0.3D;
        public double catHealth = 20.0D;
        public double catArmor = 4.0D;
        public double catMovementSpeed = 0.34D;
        public double ocelotHealth = 20.0D;
        public double ocelotMovementSpeed = 0.35D;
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
        if (this.stats == null) {
            this.stats = new AnimalStatsConfig();
            modified = true;
        }
        if (this.welfare == null) {
            this.welfare = new WelfareConfig();
            modified = true;
        }
        return modified;
    }
}
