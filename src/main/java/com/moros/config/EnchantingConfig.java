package com.moros.config;

public class EnchantingConfig {
    public Reroll reroll = new Reroll();
    public GoldenApple goldenApple = new GoldenApple();
    public int[] levelToCost = {
        100, 200, 300, 400, 500, 600, 800, 1000, 1200, 1600, 2000, 
        2400, 3200, 4000, 4800, 5200, 5800, 6000, 6200, 6400, 6600, 
        6800, 7000, 7200, 7600, 8000, 8400, 8800, 9200, 9600, 10000
    };

    public static class Reroll {
        public int experienceCost = 150;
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
    
    private static final int FALLBACK_STEP = 400;
    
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
