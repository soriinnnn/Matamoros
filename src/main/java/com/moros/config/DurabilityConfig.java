package com.moros.config;

public class DurabilityConfig {
    public ArmorConfig armor = new ArmorConfig();
    public MaterialsConfig materials = new MaterialsConfig();
    public QualityConfig quality = new QualityConfig();

    public static class ArmorConfig {
        public float globalMultiplier = 0.35F;
        public float chainmailMultiplier = 0.40F;
        public AttackWearConfig wear = new AttackWearConfig();
        public PieceMultipliersConfig pieceMultipliers = new PieceMultipliersConfig();
    }

    public static class AttackWearConfig {
        public int light = 1;
        public int medium = 2;
        public int heavy = 4;
        public int massive = 8;
        public float lightThreshold = 4.0F;
        public float mediumThreshold = 8.0F;
        public float heavyThreshold = 16.0F;
    }

    public static class PieceMultipliersConfig {
        public int boots = 4;
        public int helmet = 5;
        public int leggings = 7;
        public int chestplate = 8;
    }

    public static class QualityConfig {
        public float xpCostMultiplier = 1.25F;
    }

    public static class MaterialsConfig {
        public int wood = 16;
        public int leather = 32;
        public int stone = 32;
        public int flint = 16;
        public int copper = 80;
        public int silver = 64;
        public int gold = 64;
        public int iron = 128;
        public int ancientMetal = 160;
        public int diamond = 256;
        public int mithril = 256;
        public int netherite = 512;
        public int adamantium = 512;
    }
}
