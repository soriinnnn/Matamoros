package com.moros.config;

public class AnimalsConfig {
    public Milk milk = new Milk();
    public Manure manure = new Manure();
    public Chicken chicken = new Chicken();
    public Welfare welfare = new Welfare();
    public AnimalStats stats = new AnimalStats();
    public boolean distantAnimalAging = true;
    public int maxDistantAnimalCatchUpDays = 1;
    public int minDistantAnimalCatchUpSeconds = 30;
    public boolean distantBeehiveCatchUp = true;
    public int maxDistantBeehiveCatchUpDays = 1;
    public int minDistantBeehiveCatchUpSeconds = 30;

    public static class Milk {
        public int cowCooldownTicks = 24000;
        public int goatCooldownTicks = 24000;
        public int sheepCooldownTicks = 48000;
    }

    public static class Manure {
        public int minIntervalTicks = 12000;
        public int maxIntervalTicks = 24000;
    }

    public static class Chicken {
        public int minFeatherIntervalTicks = 6000;
        public int maxFeatherIntervalTicks = 12000;
    }

    public static class Welfare {
        public int scanIntervalTicks = 6000;
        public int maxLackTolerance = 3;
        public int scanRadius = 12;
    }

    public static class AnimalStats {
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
}
