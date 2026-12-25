package com.moros.config;

public class EnchantingConfig {
    public Reroll reroll = new Reroll();
    public GoldenApple goldenApple = new GoldenApple();
    public int[] levelToCost = {
        50, 100, 150, 200, 250, 350, 450, 550, 650, 750, 900,
        1050, 1200, 1350, 1500, 1700, 1900, 2100, 2300, 2500, 2700,
        2900, 3100, 3300, 3500, 3750, 4000, 4250, 4500, 4750, 5000
    };

    public static class Reroll {
        public int experienceCost = 50;
        public int lapisCost = 1;
    }

    public static class GoldenApple {
        public int experienceCost = 500;
        public int lapisCost = 1;
    }

    public int getCost(int level) {
        if (level <= 0) {
            return 0;
        }
        if (level > levelToCost.length) {
            return getFallbackCost(level);
        }
        return levelToCost[level - 1];
    }

    public int getLevel(int cost) {
        for (int i = 0; i < levelToCost.length; i++) {
            if (levelToCost[i] >= cost) {
                return i + 1;
            }
        }
        return getFallbackLevel(cost);
    }
    
    private static final int FALLBACK_STEP = 250;
    
    private int getFallbackCost(int level) {
        int last = levelToCost[levelToCost.length - 1];
        return last + (level - levelToCost.length) * FALLBACK_STEP;
    }
    
    private int getFallbackLevel(int cost) {
        int last = levelToCost[levelToCost.length - 1];
        int extra = Math.ceilDiv((cost - last), FALLBACK_STEP);
        return levelToCost.length + extra;
    }
}
