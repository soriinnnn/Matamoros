package com.moros.feature.entity.animal.ai.goal;

import java.util.EnumSet;
import java.util.List;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.panic.PanicHandler;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;

public class AnimalFollowParentGoal extends Goal {
    private static final int PATH_INTERVAL_TICKS = 10;
    private static final double SCAN_RANGE_HORIZONTAL = 8.0D;
    private static final double SCAN_RANGE_VERTICAL = 4.0D;
    private static final double MIN_FOLLOW_DISTANCE_SQR = 9.0D;
    private static final double MAX_FOLLOW_DISTANCE_SQR = 256.0D;

    protected final Animal animal;
    private final double speedModifier;
    private Animal parent;

    public AnimalFollowParentGoal(Animal animal, double speedModifier) {
        this.animal = animal;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.animal.getAge() >= 0) {
            return false;
        }
        this.parent = findNearestParent(this.animal, animal.getClass());
        return this.parent != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.animal.getAge() >= 0 || PanicHandler.isPanicking(this.animal) || this.parent.isRemoved() || !this.parent.isAlive()) {
            return false;
        }
        double distanceSqr = this.animal.distanceToSqr(this.parent);
        return distanceSqr >= MIN_FOLLOW_DISTANCE_SQR && distanceSqr <= MAX_FOLLOW_DISTANCE_SQR;
    }

    @Override
    public void stop() {
        this.parent = null;
    }

    @Override
    public void tick() {
        if (this.animal.getNavigation().isDone() || this.animal.tickCount % PATH_INTERVAL_TICKS == 0) {
            double speed = (FearHandler.isAfraid(this.parent) || PanicHandler.isPanicking(this.parent)) ? FearHandler.getFleeSpeed(this.parent) : this.speedModifier;
            this.animal.getNavigation().moveTo(this.parent, speed);
        }
    }
    
    private static Animal findNearestParent(Animal animal, Class<? extends Animal> parentClass) {
        List<? extends Animal> parents = animal.level().getEntitiesOfClass(parentClass, animal.getBoundingBox().inflate(SCAN_RANGE_HORIZONTAL, SCAN_RANGE_VERTICAL, SCAN_RANGE_HORIZONTAL));
        Animal nearestParent = null;
        
        double nearestDistanceSqr = Double.MAX_VALUE;
        for (Animal parent : parents) {
            if (parent.getAge() < 0) {
                continue;
            }
            double distanceSqr = animal.distanceToSqr(parent);
            if (distanceSqr <= nearestDistanceSqr) {
                nearestDistanceSqr = distanceSqr;
                nearestParent = parent;
            }
        }
        if (nearestParent == null || nearestDistanceSqr < MIN_FOLLOW_DISTANCE_SQR) {
            return null;
        }
        return nearestParent;
    }
}
