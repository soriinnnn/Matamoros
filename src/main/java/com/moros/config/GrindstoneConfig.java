package com.moros.config;

public class GrindstoneConfig {
    public Disenchant disenchant = new Disenchant();

    public static class Disenchant {
        public int level1 = 25;
        public int level2 = 60;
        public int level3 = 120;
        public int level4 = 200;
        public int level5 = 350;
        public int uniqueEnchantment = 250;
    }
}
