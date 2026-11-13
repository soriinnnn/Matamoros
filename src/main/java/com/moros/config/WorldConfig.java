package com.moros.config;

public class WorldConfig {
    public Portals portals = new Portals();
    public Structures structures = new Structures();
    public Spawners spawners = new Spawners();

    public static class Portals {
        public int bottomYMargin = 5;
        public int surfacePenaltyDurationTicks = 200;
    }

    public static class Structures {
        public int strongholdRingDistance = 16;
        public int strongholdRingSpread = 1;
        public int strongholdRingCount = 128;
        public int strongholdMinCoordinate = 12000;
        public int villageMinCoordinate = 1000;
    }

    public static class Spawners {
        public int maxSpawnCount = 10;
    }
}
