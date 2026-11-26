package com.moros.config;

public class EquipmentConfig {
    public Quality quality = new Quality();
    public Reach reach = new Reach();
    public Resistance resistance = new Resistance();
    public float vitalityRegenIntervalMultiplier = 0.5F;

    public static class Quality {
        public float xpCostMultiplier = 1.25F;
    }

    public static class Reach {
        public double playerBaseEntityReach = 1.75D;
        public double playerBaseBlockReach = 2.25D;
        public double stickEntityReachBonus = 0.5D;
        public double daggerEntityReachBonus = 0.5D;
        public double toolsEntityReachBonus = 0.75D;
        public double swordEntityReachBonus = 1.0D;
        public double lungeEntityReachBonus = 0.25D;
        public double tridentEntityReachBonus = 1.75D;
        public double maceEntityReachBonus = 1.0D;
        public double sneakLookingDownEntityReachBonus = 0.5D;
        public double sneakLookingDownBlockReachBonus = 0.5D;
    }

    public static class Resistance {
        public int threshold = 10;
    }
}
