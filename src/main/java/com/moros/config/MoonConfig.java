package com.moros.config;

public class MoonConfig {
    public Halo halo = new Halo();
    public Harvest harvest = new Harvest();
    public Blue blue = new Blue();
    public Blood blood = new Blood();
    public Lighting lighting = new Lighting();
    
    public static class Halo {
        public long dayInterval = 128L;
        public float moonScale = 8.0F;
    }

    public static class Harvest {
        public long dayOffset = 8L;
        public long dayInterval = 32L;
        public float moonScale = 8.0F;
    }

    public static class Blue {
        public long dayInterval = 128L;
        public float moonScale = 8.0F;
    }

    public static class Blood {
        public long dayInterval = 32L;
        public float moonScale = 8.0F;
        public boolean forceDayThunderstorm = true;
        public boolean buffHostileMobs = true;
        public float hostileMobFollowRange = 128.0F;
        public int witherRoseChance = 256;
        public int maxNearbyMonsters = 32;
        public boolean redFog = true;
    }

    public static class Lighting {
        public float newMoonLightMultiplier = 0.05F;
        public float fullMoonLightMultiplier = 1.2F;
        public float fullMoonLightBonus = 0.035F;
    }
}
