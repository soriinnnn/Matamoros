package com.moros.feature.world.moon;

import com.moros.config.ModConfig;
import com.moros.foundation.util.Timer;
import com.moros.feature.world.TimeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public final class BloodMoonHandler {
    private static final int MONSTER_WAVE_INTERVAL = 100;
    private static final int MONSTER_SPAWN_PER_WAVE = 2;
    private static final int MONSTER_MAX_SPAWN_BLOCK_LIGHT = 5;
    private static final float MONSTER_MIN_SPAWN_DISTANCE = 32.0F;
    private static final float MONSTER_MAX_SPAWN_DISTANCE = 64.0F;
    private static final float MONSTER_DENSITY_CHECK_RADIUS_X = 80.0F;
    private static final float MONSTER_DENSITY_CHECK_RADIUS_Y = 32.0F;
    private static final float MONSTER_DENSITY_CHECK_RADIUS_Z = 80.0F;
    private static final EntityType<?>[] SPAWNABLE_MONSTERS = new EntityType<?>[] {EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER};
    
    private static final Timer SPAWN_TIMER = new Timer(MONSTER_WAVE_INTERVAL);
    
    private BloodMoonHandler() {}
    
    public static void onSpawn(Monster monster, ServerLevel level) {
        if (TimeHelper.isDay(level.getDayTime()) || MoonSavedData.get(level).getCurrentPhase() != MoonPhaseType.BLOOD_MOON) {
            return;
        }
        applyMonsterBuff(monster);
    }

    public static void onTick(ServerLevel level) {
        if (MoonSavedData.get(level).getCurrentPhase() != MoonPhaseType.BLOOD_MOON) {
            return;
        }
        if (TimeHelper.isDay(level.getDayTime())) {
            handleDay(level);
        }
        else if (TimeHelper.isNight(level.getDayTime())) {
            handleNight(level);
        }
    }

    private static void handleDay(ServerLevel level) {
        if (!ModConfig.get().moon.blood.forceDayThunderstorm ) {
            return;
        }
        if (!level.isThundering()) {
            int remaining = (int) TimeHelper.getTicksUntilNight(level.getDayTime());
            level.setWeatherParameters(0, remaining, true, true);
        }
    }

    private static void handleNight(ServerLevel level) {
        if (level.isRaining() || level.isThundering()) {
            int remaining = (int) TimeHelper.getRemainingNightTicks(level.getDayTime());
            level.setWeatherParameters(remaining, 0, false, false);
        }
        spawnMonsterWave(level);
    }

    private static void spawnMonsterWave(ServerLevel level) {
        if (!SPAWN_TIMER.updateTimer()) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator() || player.isCreative()) {
                continue;
            }
            
            AABB box = player.getBoundingBox().inflate(MONSTER_DENSITY_CHECK_RADIUS_X, MONSTER_DENSITY_CHECK_RADIUS_Y, MONSTER_DENSITY_CHECK_RADIUS_Z);
            int nearbyMonsters = level.getEntitiesOfClass(Monster.class, box, Monster::isAlive).size();
            
            int mobSpawns = Math.min(MONSTER_SPAWN_PER_WAVE, ModConfig.get().moon.blood.maxNearbyMonsters - nearbyMonsters);
            for (int i = 0; i < mobSpawns; i++) {
                spawnMonsterNearPlayer(player, level);
            }
        }
    }

    private static void spawnMonsterNearPlayer(ServerPlayer player, ServerLevel level) {
        double angle = level.random.nextDouble() * Math.PI * 2;
        double distance = Mth.nextDouble(level.random, MONSTER_MIN_SPAWN_DISTANCE, MONSTER_MAX_SPAWN_DISTANCE);
        BlockPos targetPos = player.blockPosition().offset((int) Math.round(Math.cos(angle) * distance), 0, (int) Math.round(Math.sin(angle) * distance));

        BlockPos spawnPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, targetPos);
        if (level.getBrightness(LightLayer.BLOCK, spawnPos) >= MONSTER_MAX_SPAWN_BLOCK_LIGHT) {
            return;
        }

        BlockPos belowPos = spawnPos.below();
        if (!level.getBlockState(belowPos).isSolidRender(level, belowPos)) {
            return;
        }

        EntityType<?> entityType = SPAWNABLE_MONSTERS[level.random.nextInt(SPAWNABLE_MONSTERS.length)];
        Entity entity = entityType.create(level);
        if (!(entity instanceof Monster monster)) {
            return;
        }
        
        monster.moveTo(spawnPos.getBottomCenter(), level.random.nextFloat() * 360.0F, 0.0F);
        monster.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null);
        level.addFreshEntity(monster);
    }

    private static void applyMonsterBuff(Monster monster) {
        if (!ModConfig.get().moon.blood.buffHostileMobs) {
            return;
        }
        setAttributeValue(monster, Attributes.FOLLOW_RANGE, ModConfig.get().moon.blood.hostileMobFollowRange);
        if (monster instanceof Creeper) {
            return;
        }
        monster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, MobEffectInstance.INFINITE_DURATION, 1, false, true, false));
    }
    
    private static void setAttributeValue(LivingEntity entity, Holder<Attribute> target, double value) {
        AttributeInstance attribute = entity.getAttribute(target);
        if (attribute == null) {
            return;
        }
        attribute.setBaseValue(value);
    }
}
