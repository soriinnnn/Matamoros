package com.moros.core.world.spawner;

public interface SpawnerExhaustionAccess {
    int matamoros$getTotalSpawnedCount();

    void matamoros$setTotalSpawnedCount(int count);

    boolean matamoros$isExhausted();
}
