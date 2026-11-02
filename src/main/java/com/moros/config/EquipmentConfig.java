package com.moros.config;

public class EquipmentConfig {
    public QualityConfig quality = new QualityConfig();
    public ReachConfig reach = new ReachConfig();
    public ResistanceConfig resistance = new ResistanceConfig();

    public static class QualityConfig {
        public float xpCostMultiplier = 1.25F;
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

    public static class ResistanceConfig {
        public int threshold = 10;
        public boolean showIcon = false;
    }
}
