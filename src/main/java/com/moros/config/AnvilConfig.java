package com.moros.config;

public class AnvilConfig {
    public Iron iron = new Iron();
    public Mithril mithril = new Mithril();
    public Costs costs = new Costs();
    
    public static class Iron {
        public int maxDurability = 64;
        public int chippedThreshold = 42;
        public int damagedThreshold = 21;
        public int blockRepairAmount = 21;
    }

    public static class Mithril {
        public int maxDurability = 512;
        public int chippedThreshold = 341;
        public int damagedThreshold = 170;
        public int blockRepairAmount = 171;
    }

    public static class Costs {
        public int rename = 50;
        public int itemMaterialRepair = 100;
        public int itemMergeRepair = 250;
        public int bookMergeUpgrade = 250;
        public int enchantmentLevel1 = 175;
        public int enchantmentLevel2 = 350;
        public int enchantmentLevel3 = 700;
        public int enchantmentLevel4 = 1100;
        public int enchantmentLevel5 = 1500;
        public int uniqueEnchantment = 1000;
    }
}
