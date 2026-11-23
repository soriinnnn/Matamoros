package com.moros.config;

public class WorldConfig {
    public Portals portals = new Portals();
    public Structures structures = new Structures();
    public Spawners spawners = new Spawners();
    public Underworld underworld = new Underworld();
    public Villages villages = new Villages();
    public CatchUp catchUp = new CatchUp();

    public static class Portals {
        public int overworldMaxY = -60;
        public int underworldMaxY = -60;
    }

    public static class Structures {
        public boolean restrictStrongholds = true;
        public boolean restrictVillages = true;
        public boolean preventEnderEyeShatter = true;
        public boolean generateUnderworldDungeons = true;
        public int strongholdRingDistance = 16;
        public int strongholdRingSpread = 1;
        public int strongholdRingCount = 128;
        public int strongholdMinCoordinate = 12000;
        public int villageMinCoordinate = 1000;
    }

    public static class Spawners {
        public boolean limitSpawnerSpawns = true;
        public int maxSpawnCount = 20;
    }

    public static class Underworld {
        public boolean overrideMonsterFollowRange = true;
        public double monsterFollowRange = 48.0D;
    }

    public static class Villages {
        public boolean disableStructureVillagers = true;
        public boolean disableVillageGolems = true;
    }

    public static class CatchUp {
        public CropCatchUp crops = new CropCatchUp();
        public FurnaceCatchUp furnace = new FurnaceCatchUp();
        public BrewingCatchUp brewing = new BrewingCatchUp();
        public AnimalCatchUp animals = new AnimalCatchUp();
        public BeehiveCatchUp beehive = new BeehiveCatchUp();
        public CopperCatchUp copper = new CopperCatchUp();

        public static class CropCatchUp {
            public boolean enabled = true;
            public int minSeconds = 60;
            public int maxDays = 7;
        }

        public static class FurnaceCatchUp {
            public boolean enabled = true;
            public int minSeconds = 30;
            public int maxDays = 1;
        }

        public static class BrewingCatchUp {
            public boolean enabled = true;
            public int minSeconds = 20;
            public int maxDays = 1;
        }

        public static class AnimalCatchUp {
            public boolean enabled = true;
            public int minSeconds = 30;
            public int maxDays = 1;
        }

        public static class BeehiveCatchUp {
            public boolean enabled = true;
            public int minSeconds = 30;
            public int maxDays = 1;
        }

        public static class CopperCatchUp {
            public boolean enabled = true;
            public int minSeconds = 30;
            public int maxDays = 7;
        }
    }
}
