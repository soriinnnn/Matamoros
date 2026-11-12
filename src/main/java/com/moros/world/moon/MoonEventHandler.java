package com.moros.world.moon;

import com.moros.config.ModConfig;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public final class MoonEventHandler {
    public static final long NIGHT_START_TICK = 12500L;
    public static final long NIGHT_END_TICK = 23000L;

    private static final int BLOOD_MOON_TICK_INTERVAL = 100;
    private static final ResourceLocation BLOOD_MOON_RANGE_ID = ResourceLocation.fromNamespaceAndPath("matamoros", "blood_moon_follow_range");
    private static final EntityType<?>[] BLOOD_MOON_MOBS = new EntityType<?>[] {
            EntityType.ZOMBIE,
            EntityType.SKELETON,
            EntityType.SPIDER
    };
    
    private static final int MOB_SPAWN_PER_WAVE = 2;
    private static final int MOB_MAX_SPAWN_BLOCK_LIGHT = 5;
    private static final float MOB_MIN_SPAWN_DISTANCE = 32.0F;
    private static final float MOB_MAX_SPAWN_DISTANCE = 64.0F;
    private static final float MOB_DENSITY_RADIUS_X = 80.0F;
    private static final float MOB_DENSITY_RADIUS_Y = 32.0F;
    private static final float MOB_DENSITY_RADIUS_Z = 80.0F;
    
    public MoonEventHandler() {}

    public static void initialize() {
        ServerTickEvents.END_WORLD_TICK.register(MoonEventHandler::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> join(handler.getPlayer()));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> worldChange(player, destination));
        ServerEntityEvents.ENTITY_LOAD.register(MoonEventHandler::onEntityLoad);
    }

    private static void join(ServerPlayer player) {
        MoonSavedData.get(player.serverLevel()).syncToPlayer(player);
    }

    private static void worldChange(ServerPlayer player, ServerLevel destination) {
        if (destination.dimension() == Level.OVERWORLD) {
            MoonSavedData.get(destination).syncToPlayer(player);
        }
    }

    private static void onEntityLoad(Entity entity, ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD || !(entity instanceof Monster monster)) {
            return;
        }
        if (!isNight(level) || MoonSavedData.get(level).getCurrentPhase() != MoonPhaseType.BLOOD_MOON) {
            return;
        }
        if (ModConfig.get().moon.blood.buffHostileMobs) {
            applyBloodMoonBuff(monster);
        }
    }

    private static void tick(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        MoonSavedData.get(level).update(level);
        if (MoonSavedData.get(level).getCurrentPhase() == MoonPhaseType.BLOOD_MOON) {
            handleBloodMoon(level);
        }
    }

    public static boolean isNight(Level level) {
        long timeDay = level.getDayTime() % MoonCycleCalculator.TICKS_PER_DAY;
        return timeDay >= NIGHT_START_TICK && timeDay <= NIGHT_END_TICK;
    }

    private static void handleBloodMoon(ServerLevel level) {
        if (level.getGameTime() % BLOOD_MOON_TICK_INTERVAL != 0) {
            return;
        }
        long timeDay = level.getDayTime() % MoonCycleCalculator.TICKS_PER_DAY;
        if (!isNight(level)) {
            handleBloodMoonDay(level, timeDay);
        } 
        else {
            handleBloodMoonNight(level, timeDay);
        }
    }

    private static void handleBloodMoonDay(ServerLevel level, long timeDay) {
        if (ModConfig.get().moon.blood.forceDayThunderstorm && !level.isThundering()) {
            int remaining = (int) (NIGHT_START_TICK - timeDay);
            level.setWeatherParameters(0, remaining, true, true);
        }
    }

    private static void handleBloodMoonNight(ServerLevel level, long timeDay) {
        if (level.isRaining() || level.isThundering()) {
            int remaining = (int) (MoonCycleCalculator.TICKS_PER_DAY - timeDay);
            level.setWeatherParameters(remaining, 0, false, false);
        }
        spawnBloodMoonWaves(level);
    }

    private static void applyBloodMoonBuff(Monster monster) {
        applyFollowRange(monster, ModConfig.get().moon.blood.hostileMobFollowRange);
        if (monster instanceof Creeper) {
            return;
        }
        monster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, MobEffectInstance.INFINITE_DURATION, 1, false, true, false));
    }
    
    private static void applyFollowRange(Monster monster, float followRange) {
        AttributeInstance attribute = monster.getAttribute(Attributes.FOLLOW_RANGE);
        if (attribute == null || attribute.hasModifier(BLOOD_MOON_RANGE_ID)) {
            return;
        }
        double bonus = followRange - attribute.getBaseValue();
        attribute.addPermanentModifier(new AttributeModifier(BLOOD_MOON_RANGE_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
    }

    private static void spawnBloodMoonWaves(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator() || player.isCreative()) {
                continue;
            }
            AABB box = player.getBoundingBox().inflate(MOB_DENSITY_RADIUS_X, MOB_DENSITY_RADIUS_Y, MOB_DENSITY_RADIUS_Z);
            int nearbyMonsters = level.getEntitiesOfClass(Monster.class, box, Monster::isAlive).size();
            int mobSpawns = Math.min(MOB_SPAWN_PER_WAVE, ModConfig.get().moon.blood.maxNearbyMonsters - nearbyMonsters);
            for (int i = 0; i < mobSpawns; i++) {
                spawnHostileMobNearPlayer(player, level);
            }
        }
    }
    
    private static void spawnHostileMobNearPlayer(ServerPlayer player, ServerLevel level) {
        double angle = level.random.nextDouble() * Math.PI * 2;
        double distance = Mth.nextDouble(level.random, MOB_MIN_SPAWN_DISTANCE, MOB_MAX_SPAWN_DISTANCE);
        BlockPos targetPos = player.blockPosition().offset((int) Math.round(Math.cos(angle) * distance), 0, (int) Math.round(Math.sin(angle) * distance));

        BlockPos spawnPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, targetPos);
        if (level.getBrightness(LightLayer.BLOCK, spawnPos) >= MOB_MAX_SPAWN_BLOCK_LIGHT) {
            return;
        }

        BlockPos belowPos = spawnPos.below();
        if (!level.getBlockState(belowPos).isSolidRender(level, belowPos)) {
            return;
        }

        EntityType<?> entityType = BLOOD_MOON_MOBS[level.random.nextInt(BLOOD_MOON_MOBS.length)];
        Entity entity = entityType.create(level);
        if (!(entity instanceof Monster monster)) {
            return;
        }
        monster.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
        monster.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null);
        level.addFreshEntity(monster);
    }
}
