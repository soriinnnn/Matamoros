package com.moros.config;

public class AnvilConfig {
    public int maxDurability = 64;
    public int chippedThreshold = 42;
    public int damagedThreshold = 21;
    public int ironBlockRepairAmount = 21;
    public Costs costs = new Costs();

    public static class Costs {
        public int rename = 25;
        public int materialRepairPerUnit = 35;
        public int itemMergeRepair = 60;
        public int bookMergeUpgrade = 100;
        public int highValueEnchantment = 350;
        public int enchantmentLevel1 = 60;
        public int enchantmentLevel2 = 120;
        public int enchantmentLevel3 = 180;
        public int enchantmentLevel4 = 250;
        public int enchantmentLevel5Plus = 350;
    }
}
