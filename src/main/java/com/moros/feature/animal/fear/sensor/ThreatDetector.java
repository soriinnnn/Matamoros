package com.moros.feature.animal.fear.sensor;

import com.moros.core.config.FearConfig;
import com.moros.core.config.ModConfig;
import com.moros.core.item.trait.LeatherTraits;
import com.moros.feature.animal.fear.FearHandler;
import com.moros.feature.animal.fear.FearType;
import com.moros.feature.animal.tame.TamingHandler;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class ThreatDetector
{
    private ThreatDetector() {}

    public static boolean validateThreat(Mob mob, LivingEntity threat) {
        if (threat == null || !threat.isAlive() || threat.isRemoved() || TamingHandler.isTamed(mob)) {
            return false;
        }
        if (threat instanceof Player player && player.isSpectator()) {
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

    public static boolean isValidThreat(Mob mob, LivingEntity entity, boolean herdAfraid) {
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
    }

    public static boolean isValidThreat(Mob mob, Player player, boolean herdAfraid) {
        if (player == null || !player.isAlive() || player.isRemoved() || player.isSpectator() || TamingHandler.isTamed(mob)) {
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
