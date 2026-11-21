package com.moros.feature.world.moon;

import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.Heightmap;

public final class HaloMoonHandler {
    private static final int SURFACE_Y_TOLERANCE = 2;
    public static final WeightedRandomList<MobSpawnSettings.SpawnerData> SLIME_SPAWNS = WeightedRandomList.create(new MobSpawnSettings.SpawnerData(EntityType.SLIME, 100, 1, 4));

    private HaloMoonHandler() {}

    public static boolean shouldReplaceWithSlimes(LevelAccessor level, MobCategory category, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel) || !ModConfig.get().moon.halo.replaceMonstersWithSlimes || category != MobCategory.MONSTER) {
            return false;
        }
        if (serverLevel.dimension() != Level.OVERWORLD || TimeHelper.isDay(serverLevel.getDayTime())) {
            return false;
        }
        if (MoonSavedData.get(serverLevel).getCurrentPhase() != MoonPhaseType.HALO_MOON) {
            return false;
        }
        return isValidPosition(level, pos);
    }

    private static boolean isValidPosition(LevelAccessor level, BlockPos pos) {
        if (level.canSeeSky(pos)) {
            return true;
        }
        int surfaceY = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos).getY();
        return pos.getY() >= surfaceY - SURFACE_Y_TOLERANCE;
    }
}
