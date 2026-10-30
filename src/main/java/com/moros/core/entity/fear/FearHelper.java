package com.moros.core.entity.fear;

import com.moros.core.config.ModConfig;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import com.moros.feature.animal.tame.TamingHandler;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public final class FearHelper {
    private static final int ATTACK_MEMORY_TICKS = 100;

    private static final Map<EntityType<?>, SoundEvent> FEAR_SOUNDS = Map.ofEntries(
        Map.entry(EntityType.COW, SoundEvents.COW_HURT),
        Map.entry(EntityType.CHICKEN, SoundEvents.CHICKEN_HURT),
        Map.entry(EntityType.GOAT, SoundEvents.GOAT_HURT),
        Map.entry(EntityType.PIG, SoundEvents.PIG_HURT),
        Map.entry(EntityType.SHEEP, SoundEvents.SHEEP_HURT),
        Map.entry(EntityType.MOOSHROOM, SoundEvents.COW_HURT),
        Map.entry(EntityType.RABBIT, SoundEvents.RABBIT_HURT),
        Map.entry(EntityType.HORSE, SoundEvents.HORSE_ANGRY),
        Map.entry(EntityType.DONKEY, SoundEvents.DONKEY_ANGRY),
        Map.entry(EntityType.MULE, SoundEvents.MULE_ANGRY),
        Map.entry(EntityType.LLAMA, SoundEvents.LLAMA_ANGRY), 
        Map.entry(EntityType.CAMEL, SoundEvents.CAMEL_AMBIENT),
        Map.entry(EntityType.CAT, SoundEvents.CAT_HISS),
        Map.entry(EntityType.OCELOT, SoundEvents.OCELOT_HURT)
    );

    public static void playFearSound(Mob mob) {
        SoundEvent sound = FEAR_SOUNDS.get(mob.getType());
        if (sound != null) {
            float pitch = (mob.getRandom().nextFloat() - mob.getRandom().nextFloat()) * 0.2F + 1.0F;
            mob.playSound(sound, 1.0F, pitch);
        }
    }

    public static void setCurrentFear(Mob mob, FearType type) {
        if (!(mob instanceof FearAccess access) || type == null) {
            return;
        }
        access.matamoros$setCurrentFear(type);
    }

    public static void clearCurrentFear(Mob mob) {
        setCurrentFear(mob, FearType.NONE);
    }
    
    public static Set<FearType> getFearsOf(Mob mob) {
        if (!(mob instanceof FearAccess access)) {
            return Collections.emptySet();
        }
        return access.matamoros$getFears();
    }

    public static FearType getFearTypeOf(LivingEntity target) {
        if (target instanceof Player) {
            return FearType.PLAYER;
        }
        if (target instanceof Enemy) {
            return FearType.MONSTER;
        }
        return FearType.NONE;
    }
    
    public static boolean isAfraid(Mob mob) {
        return mob instanceof FearAccess access && access.matamoros$getCurrentFear() != null && access.matamoros$getCurrentFear() != FearType.NONE;
    }

    public static boolean isAfraidOf(Mob mob, FearType type) {
        return mob instanceof FearAccess access && access.matamoros$getCurrentFear() != null && access.matamoros$getCurrentFear() == type;
    }

    public static boolean isNearby(Mob mob, LivingEntity target, double distance) {
        return mob.distanceToSqr(target) <= distance * distance;
    }

    public static boolean isHoldingFood(Mob mob, LivingEntity target) {
        return mob instanceof Animal animal && (animal.isFood(target.getMainHandItem()) || animal.isFood(target.getOffhandItem()));
    }

    public static boolean isDetected(Mob mob, LivingEntity target, double detectionDistance, double sneakDistance) {
        double distanceSqr = mob.distanceToSqr(target);
        if (distanceSqr > detectionDistance * detectionDistance) {
            return false;
        }
        double sneakDistanceSqr = sneakDistance * sneakDistance;
        if (ModConfig.get().fear.general.sneakStealth && target.isCrouching()) {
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
        if (mob instanceof FearAccess access) {
            return access.matamoros$getFleeSpeedModifier();
        }
        return 1.8F;
    }

    public static float getDetectionDistance(Mob mob) {
        if (mob instanceof FearAccess access) {
            return access.matamoros$getDetectionDistance();
        }
        return 16.0F;
    }

    public static float getSneakDetectionDistance(Mob mob) {
        if (mob instanceof FearAccess access) {
            return access.matamoros$getSneakDetectionDistance();
        }
        return 8.0F;
    }
}
