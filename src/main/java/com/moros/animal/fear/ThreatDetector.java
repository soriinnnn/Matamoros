package com.moros.animal.fear;

import com.moros.config.FearConfig;
import com.moros.config.ModConfig;
import com.moros.equipment.trait.LeatherTraits;
import com.moros.animal.tame.TamingHandler;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class ThreatDetector {
    private ThreatDetector() {}

    public static boolean validateThreat(Mob mob, LivingEntity threat) {
        if (threat == null || !threat.isAlive() || threat.isRemoved()) {
            return false;
        }
        if (threat instanceof Player player && (player.isSpectator() || TamingHandler.isTamed(mob))) {
            return false;
        }
        FearConfig.GeneralConfig config = ModConfig.get().fear.general;
        float detectionDistance = FearHandler.getDetectionDistance(mob);
        return FearHandler.isNearby(mob, threat, detectionDistance * config.herdPanicMultiplier);
    }

    public static LivingEntity findNearbyThreat(Mob mob) {
        FearConfig.GeneralConfig config = ModConfig.get().fear.general;
        float detectionDistance = FearHandler.getDetectionDistance(mob);
        boolean herdAfraid = config.herdPanic && FearHandler.isHerdAfraid(mob, config.herdPanicRange);
        float panicDistance = herdAfraid ? detectionDistance * config.herdPanicMultiplier : detectionDistance;
        
        List<LivingEntity> nearbyThreats = mob.level().getEntitiesOfClass(
                LivingEntity.class,
                mob.getBoundingBox().inflate(panicDistance),
                entity -> ThreatDetector.isValidThreat(mob, entity, herdAfraid)
        );
        
        if (nearbyThreats.isEmpty()) {
            return null;
        }
        return nearbyThreats.stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
    }

    private static boolean isValidThreat(Mob mob, LivingEntity entity, boolean herdAfraid) {
        if (entity == mob || entity == null || !entity.isAlive() || entity.isRemoved()) {
            return false;
        }
        
        Set<FearType> fears = FearHandler.getFearsOf(mob);
        if (!fears.contains(FearHandler.getFearTypeOf(entity))) {
            return false;
        }
        if (entity instanceof Player player) {
            return isValidThreat(mob, player, herdAfraid);
        }
        return false;
        /*
        Set<EntityType<?>> specificFears = FearHandler.getSpecificFearsOf(mob);
        if (!specificFears.isEmpty() && !specificFears.contains(entity.getType())) {
            return false;
        }
        if (herdAfraid) {
            return true;
        }
        return FearHandler.isNearby(mob, entity, FearHandler.getDetectionDistance(mob)) && mob.getSensing().hasLineOfSight(entity);*/
    }

    private static boolean isValidThreat(Mob mob, Player player, boolean herdAfraid) {
        if (player.isSpectator() || TamingHandler.isTamed(mob)) {
            return false;
        }
        if (herdAfraid) {
            return true;
        }
        if (player.isCreative() || LeatherTraits.hasAnimalStealth(player)) {
            return false;
        }
        float detectionDistance = FearHandler.getDetectionDistance(mob);
        float sneakDistance = FearHandler.getSneakDetectionDistance(mob);
        return !(player.isCrouching() && FearHandler.isHoldingFood(mob, player)) && FearHandler.isDetected(mob, player, detectionDistance, sneakDistance);
    }
}
