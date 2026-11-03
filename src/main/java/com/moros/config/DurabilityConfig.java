package com.moros.config;

public class DurabilityConfig {
    public Armor armor = new Armor();
    public Materials materials = new Materials();

    public static class Armor {
        public float globalMultiplier = 0.35F;
        public float chainmailMultiplier = 0.40F;
        public AttackWear wear = new AttackWear();
        public PieceMultipliers pieceMultipliers = new PieceMultipliers();
    }

    public static class AttackWear {
        public int light = 1;
        public int medium = 2;
        public int heavy = 4;
        public int massive = 8;
        public float lightThreshold = 4.0F;
        public float mediumThreshold = 8.0F;
        public float heavyThreshold = 16.0F;
    }

    public static class PieceMultipliers {
        public int boots = 4;
        public int helmet = 5;
        public int leggings = 7;
        public int chestplate = 8;
    }

    public static class Materials {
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
