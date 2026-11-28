package com.moros.config;

public class FearConfig {
    public General general = new General();
    public Camel camel = new Camel();
    public Cat cat = new Cat();
    public Chicken chicken = new Chicken();
    public Cow cow = new Cow();
    public Goat goat = new Goat();
    public Horse horse = new Horse();
    public Ocelot ocelot = new Ocelot();
    public Pig pig = new Pig();
    public Rabbit rabbit = new Rabbit();
    public Sheep sheep = new Sheep();
    public Wolf wolf = new Wolf();

    public static class General {
        public boolean sneakStealth = true;
        public boolean herdPanic = true;
        public double herdPanicRange = 12.0D;
        public float herdPanicMultiplier = 1.5F;
        public int lostSightTicks = 100;
    }

    public static class Camel {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 2.2F;
    }

    public static class Cat {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 1.8F;
    }

    public static class Chicken {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 1.8F;
    }

    public static class Cow {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 1.8F;
    }

    public static class Goat {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 2.0F;
        public boolean counterAttack = true;
        public float counterAttackChance = 0.5F;
        public int counterAttackDurationTicks = 60;
    }

    public static class Horse {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 2.15F;
    }

    public static class Ocelot {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 1.8F;
    }

    public static class Pig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 1.8F;
    }

    public static class Rabbit {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 2.2F;
    }

    public static class Sheep {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 1.8F;
    }

    public static class Wolf {
        public float detectionDistance = 12.0F;
        public float sneakDetectionDistance = 6.0F;
        public float speedModifier = 1.6F;
    }
}
