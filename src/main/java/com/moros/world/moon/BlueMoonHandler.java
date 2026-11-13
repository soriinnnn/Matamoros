package com.moros.world.moon;

import com.moros.core.util.Timer;
import com.moros.world.TimeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

public final class BlueMoonHandler {
    private static final int ANIMAL_SPAWN_INTERVAL = 1200;
    private static final float ANIMAL_MIN_SPAWN_DISTANCE = 48.0F;
    private static final float ANIMAL_MAX_SPAWN_DISTANCE = 96.0F;
    private static final EntityType<?>[] SPAWNABLE_ANIMALS = new EntityType<?>[] {EntityType.COW, EntityType.SHEEP, EntityType.PIG, EntityType.CHICKEN};
    
    private static final Timer SPAWN_TIMER = new Timer(ANIMAL_SPAWN_INTERVAL);

    private BlueMoonHandler() {}
    
    public static boolean shouldSuppressMonsters(LevelAccessor level, MobCategory category) {
        if (!(level instanceof ServerLevel serverLevel) || category != MobCategory.MONSTER) {
            return false;
        }
        if (serverLevel.dimension() != Level.OVERWORLD || TimeHelper.isDay(serverLevel.getDayTime())) {
            return false;
        }
        return MoonSavedData.get(serverLevel).getCurrentPhase() == MoonPhaseType.BLUE_MOON;
    }

    public static void onTick(ServerLevel level) {
        if (MoonSavedData.get(level).getCurrentPhase() != MoonPhaseType.BLUE_MOON) {
            return;
        }
        if (TimeHelper.isDay(level.getDayTime())) {
            return;
        }
        handleNight(level);
    }

    private static void handleNight(ServerLevel level) {
        if (level.isRaining() || level.isThundering()) {
            int remaining = (int) TimeHelper.getRemainingNightTicks(level.getDayTime());
            level.setWeatherParameters(remaining, 0, false, false);
        }
        spawnAnimalsNearPlayers(level);
    }

    private static void spawnAnimalsNearPlayers(ServerLevel level) {
        if (TimeHelper.getDay(level.getDayTime()) == 0 || !SPAWN_TIMER.updateTimer()) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator() || player.isCreative()) {
                continue;
            }
            spawnAnimalNearPlayer(player, level);
        }
    }

    private static void spawnAnimalNearPlayer(ServerPlayer player, ServerLevel level) {
        double angle = level.random.nextDouble() * Math.PI * 2;
        double distance = Mth.nextDouble(level.random, ANIMAL_MIN_SPAWN_DISTANCE, ANIMAL_MAX_SPAWN_DISTANCE);
        BlockPos targetPos = player.blockPosition().offset((int) Math.round(Math.cos(angle) * distance), 0, (int) Math.round(Math.sin(angle) * distance));

        BlockPos spawnPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, targetPos);
        BlockPos belowPos = spawnPos.below();
        if (!level.getBlockState(belowPos).isSolidRender(level, belowPos)) {
            return;
        }

        EntityType<?> entityType = SPAWNABLE_ANIMALS[level.random.nextInt(SPAWNABLE_ANIMALS.length)];
        Entity entity = entityType.create(level);
        if (!(entity instanceof Mob mob)) {
            return;
        }
        
        mob.moveTo(spawnPos.getBottomCenter(), level.random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null);
        level.addFreshEntity(mob);
    }
}
