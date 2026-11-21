package com.moros.feature.entity.animal.ai.goal;

import java.util.EnumSet;
import java.util.List;

import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.panic.PanicHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

public class AnimalBreedGoal extends Goal {
    private static final int LOVE_TICKS = 40;
    private static final int PATH_INTERVAL_TICKS = 10;
    private static final double BREED_SEARCH_RANGE = 8.0D;
    private static final double MIN_BREED_DISTANCE_SQR = 9.0D;
    private static final TargetingConditions PARTNER_TARGETING = TargetingConditions.forNonCombat().range(BREED_SEARCH_RANGE).ignoreLineOfSight();

    protected final Animal animal;
    private final double speedModifier;
    private final Class<? extends Animal> partnerClass;
    private Animal partner;
    private int loveTimer;

    public AnimalBreedGoal(Animal animal, double speedModifier) {
        this(animal, speedModifier, animal.getClass());
    }

    public AnimalBreedGoal(Animal animal, double speedModifier, Class<? extends Animal> partnerClass) {
        this.animal = animal;
        this.partnerClass = partnerClass;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.animal.isInLove()) {
            return false;
        }
        this.partner = findNearestPartner(this.animal, this.animal.level(), this.partnerClass);
        return this.partner != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.partner.isRemoved() && this.partner.isAlive() && this.partner.isInLove() && !PanicHandler.isPanicking(this.partner) && !FearHandler.isAfraid(this.partner) && this.loveTimer < LOVE_TICKS;
    }

    @Override
    public void stop() {
        this.partner = null;
        this.loveTimer = 0;
    }

    @Override
    public void tick() {
        if (this.animal.getNavigation().isDone() || this.animal.tickCount % PATH_INTERVAL_TICKS == 0) {
            this.animal.getNavigation().moveTo(this.partner, this.speedModifier);
        }
        this.animal.getLookControl().setLookAt(this.partner, 10.0F, (float) this.animal.getMaxHeadXRot());
        this.loveTimer++;
        if (this.loveTimer >= LOVE_TICKS && this.animal.distanceToSqr(this.partner) < MIN_BREED_DISTANCE_SQR) {
            this.animal.spawnChildFromBreeding((ServerLevel) this.animal.level(), this.partner);
        }
    }

    private static Animal findNearestPartner(Animal animal, Level level, Class<? extends Animal> partnerClass) {
        List<? extends Animal> partners = level.getNearbyEntities(partnerClass, PARTNER_TARGETING, animal, animal.getBoundingBox().inflate(BREED_SEARCH_RANGE));
        Animal nearestPartner = null;

        double nearestDistanceSqr = Double.MAX_VALUE;
        for (Animal partner : partners) {
            if (animal.canMate(partner) && !PanicHandler.isPanicking(partner) && !FearHandler.isAfraid(partner)) {
                double distanceSqr = animal.distanceToSqr(partner);
                if (distanceSqr < nearestDistanceSqr) {
                    nearestPartner = partner;
                    nearestDistanceSqr = distanceSqr;
                }
            }
        }
        return nearestPartner;
    }
}
