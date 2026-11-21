package com.moros.feature.world.spawner;

import com.moros.config.ModConfig;
import com.moros.config.WorldConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class SpawnerExhaustionHandler {
    public static final String TOTAL_SPAWNED_COUNT_TAG = "TotalSpawnedCount";

    private SpawnerExhaustionHandler() {}
    
    public static boolean isExhausted(int totalSpawnedCount) {
        WorldConfig.Spawners config = ModConfig.get().world.spawners;
        return config.limitSpawnerSpawns && totalSpawnedCount >= config.maxSpawnCount;
    }

    public static void markDirtyAndSync(BaseSpawner spawner, ServerLevel serverLevel, BlockPos blockPos) {
        BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos);
        if (!(blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) || spawnerBlockEntity.getSpawner() != spawner) {
            return;
        }
        spawnerBlockEntity.setChanged();
        BlockState blockState = serverLevel.getBlockState(blockPos);
        serverLevel.sendBlockUpdated(blockPos, blockState, blockState, 4);
    }
}
