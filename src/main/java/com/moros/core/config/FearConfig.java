package com.moros.core.config;

public class FearConfig {
    public GeneralConfig general = new GeneralConfig();
    public CamelConfig camel = new CamelConfig();
    public CatConfig cat = new CatConfig();
    public ChickenConfig chicken = new ChickenConfig();
    public CowConfig cow = new CowConfig();
    public GoatConfig goat = new GoatConfig();
    public HorseConfig horse = new HorseConfig();
    public OcelotConfig ocelot = new OcelotConfig();
    public PigConfig pig = new PigConfig();
    public RabbitConfig rabbit = new RabbitConfig();
    public SheepConfig sheep = new SheepConfig();
    public WolfConfig wolf = new WolfConfig();

    public static class GeneralConfig {
        public boolean sneakStealth = true;
        public boolean herdPanic = true;
        public double herdPanicRange = 12.0D;
        public float herdPanicMultiplier = 1.5F;
        public int lostSightTicks = 100;
    }

    public static class CamelConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 3.0F;
    }

    public static class CatConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 2.0F;
    }

    public static class ChickenConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 1.8F;
    }

    public static class CowConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 2.0F;
    }

    public static class GoatConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 1.8F;
        public boolean counterAttack = true;
        public float counterAttackChance = 0.5F;
        public int counterAttackDurationTicks = 60;
    }

    public static class HorseConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 2.4F;
    }

    public static class OcelotConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 2.0F;
    }

    public static class PigConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 1.8F;
    }

    public static class RabbitConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 10.0F;
        public float fleeSpeedModifier = 2.2F;
    }

    public static class SheepConfig {
        public float detectionDistance = 16.0F;
        public float sneakDetectionDistance = 6.0F;
        public float fleeSpeedModifier = 2.0F;
    }

    public static class WolfConfig {
        public float detectionDistance = 12.0F;
        public float sneakDetectionDistance = 6.0F;
        public float speedModifier = 1.8F;
    }

    public boolean validate() {
        boolean modified = false;
        if (this.general == null) {
            this.general = new GeneralConfig();
            modified = true;
        }
        if (this.camel == null) {
            this.camel = new CamelConfig();
            modified = true;
        }
        if (this.cat == null) {
            this.cat = new CatConfig();
            modified = true;
        }
        if (this.chicken == null) {
            this.chicken = new ChickenConfig();
            modified = true;
        }
        if (this.cow == null) {
            this.cow = new CowConfig();
            modified = true;
        }
        if (this.goat == null) {
            this.goat = new GoatConfig();
            modified = true;
        }
        if (this.horse == null) {
            this.horse = new HorseConfig();
            modified = true;
        }
        if (this.ocelot == null) {
            this.ocelot = new OcelotConfig();
            modified = true;
        }
        if (this.pig == null) {
            this.pig = new PigConfig();
            modified = true;
        }
        if (this.rabbit == null) {
            this.rabbit = new RabbitConfig();
            modified = true;
        }
        if (this.sheep == null) {
            this.sheep = new SheepConfig();
            modified = true;
        }
        if (this.wolf == null) {
            this.wolf = new WolfConfig();
            modified = true;
        }
        return modified;
    }
}
