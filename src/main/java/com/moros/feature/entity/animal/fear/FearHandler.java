package com.moros.feature.entity.animal.fear;

import com.moros.config.ModConfig;
import com.moros.feature.entity.animal.tame.TamingHandler;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

import com.moros.core.tag.ModTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

public final class FearHandler {
    private static final int ATTACK_MEMORY_TICKS = 100;

    private static final Map<EntityType<?>, SoundEvent> FEAR_SOUNDS = new IdentityHashMap<>();

    static {
        FEAR_SOUNDS.put(EntityType.COW, SoundEvents.COW_HURT);
        FEAR_SOUNDS.put(EntityType.CHICKEN, SoundEvents.CHICKEN_HURT);
        FEAR_SOUNDS.put(EntityType.GOAT, SoundEvents.GOAT_HURT);
        FEAR_SOUNDS.put(EntityType.PIG, SoundEvents.PIG_HURT);
        FEAR_SOUNDS.put(EntityType.SHEEP, SoundEvents.SHEEP_HURT);
        FEAR_SOUNDS.put(EntityType.MOOSHROOM, SoundEvents.COW_HURT);
        FEAR_SOUNDS.put(EntityType.RABBIT, SoundEvents.RABBIT_HURT);
        FEAR_SOUNDS.put(EntityType.HORSE, SoundEvents.HORSE_ANGRY);
        FEAR_SOUNDS.put(EntityType.DONKEY, SoundEvents.DONKEY_ANGRY);
        FEAR_SOUNDS.put(EntityType.MULE, SoundEvents.MULE_ANGRY);
        FEAR_SOUNDS.put(EntityType.LLAMA, SoundEvents.LLAMA_ANGRY);
        FEAR_SOUNDS.put(EntityType.CAMEL, SoundEvents.CAMEL_AMBIENT);
        FEAR_SOUNDS.put(EntityType.CAT, SoundEvents.CAT_HISS);
        FEAR_SOUNDS.put(EntityType.OCELOT, SoundEvents.OCELOT_HURT);
    }

    private FearHandler() {}

    public static void playFearSound(Mob mob) {
        SoundEvent sound = FEAR_SOUNDS.get(mob.getType());
        if (sound != null) {
            float pitch = (mob.getRandom().nextFloat() - mob.getRandom().nextFloat()) * 0.2F + 1.0F;
            mob.playSound(sound, 1.0F, pitch);
        }
    }

    public static void setCurrentFear(Mob mob, FearType type) {
        if (!(mob instanceof Fearful fearful) || type == null) {
            return;
        }
        fearful.matamoros$setCurrentFear(type);
    }

    public static void clearCurrentFear(Mob mob) {
        setCurrentFear(mob, FearType.NONE);
    }

    public static Set<FearType> getFearsOf(Mob mob) {
        return FearProfiles.getProfile(mob.getType()).getFears();
    }
    
    public static Set<EntityType<?>> getSpecificFearsOf(Mob mob) {
        return FearProfiles.getProfile(mob.getType()).getSpecificFears();
    }

    public static FearType getFearTypeOf(LivingEntity target) {
        if (target instanceof Player) {
            return FearType.PLAYER;
        }
        if (target instanceof Monster) {
            return FearType.MONSTER;
        }
        if (target != null && target.getType().is(ModTags.EntityTypes.PREDATORS)) {
            return FearType.PREDATOR;
        }
        return FearType.NONE;
    }

    public static boolean isAfraid(Mob mob) {
        return mob instanceof Fearful fearful && fearful.matamoros$getCurrentFear() != null && fearful.matamoros$getCurrentFear() != FearType.NONE;
    }

    public static boolean isAfraidOf(Mob mob, FearType type) {
        return mob instanceof Fearful fearful && fearful.matamoros$getCurrentFear() != null && fearful.matamoros$getCurrentFear() == type;
    }

    public static boolean isNearby(Mob mob, LivingEntity target, double distance) {
        return mob.distanceToSqr(target) <= distance * distance;
    }

    public static boolean isHoldingFood(Mob mob, LivingEntity target) {
        return mob instanceof Animal animal && (animal.isFood(target.getMainHandItem()) || animal.isFood(target.getOffhandItem()));
    }

    public static boolean isSneaking(LivingEntity target) {
        return target.isCrouching() || target.isVisuallyCrawling();
    }

    public static boolean isDetected(Mob mob, LivingEntity target, double detectionDistance, double sneakDistance) {
        double distanceSqr = mob.distanceToSqr(target);
        if (distanceSqr > detectionDistance * detectionDistance) {
            return false;
        }
        double sneakDistanceSqr = sneakDistance * sneakDistance;
        if (ModConfig.get().fear.general.sneakStealth && isSneaking(target)) {
            return distanceSqr <= sneakDistanceSqr && mob.getSensing().hasLineOfSight(target);
        }
        return distanceSqr <= sneakDistanceSqr || mob.getSensing().hasLineOfSight(target);
    }

    public static boolean isHerdAfraid(Mob mob, double range) {
        return !mob.level().getEntities(
            mob.getType(),
            mob.getBoundingBox().inflate(range),
            ally -> ally != mob && isAfraid((Mob) ally)
        ).isEmpty();
    }

    public static boolean isHerdAfraidOf(Mob mob, double range, FearType type) {
        return !mob.level().getEntities(
            mob.getType(),
            mob.getBoundingBox().inflate(range),
            ally -> ally != mob && isAfraidOf((Mob) ally, type)
        ).isEmpty();
    }

    public static boolean wasAttackedSince(Mob mob, int lastHandledHurtTime) {
        int lastHurtTime = mob.getLastHurtByMobTimestamp();
        return mob.getLastHurtByMob() != null && lastHurtTime > lastHandledHurtTime && mob.tickCount - lastHurtTime <= ATTACK_MEMORY_TICKS;
    }

    public static boolean shouldFearAttacker(Mob mob, LivingEntity attacker) {
        if (attacker == null || !attacker.isAlive() || attacker.isRemoved()) {
            return false;
        }
        return attacker instanceof Player && !TamingHandler.isTamed(mob);
    }

    public static float getFleeSpeed(Mob mob) {
        return FearProfiles.getProfile(mob.getType()).getFleeSpeedModifier();
    }

    public static float getDetectionDistance(Mob mob) {
        return FearProfiles.getProfile(mob.getType()).getDetectionDistance();
    }

    public static float getSneakDetectionDistance(Mob mob) {
        return FearProfiles.getProfile(mob.getType()).getSneakDetectionDistance();
    }
}
