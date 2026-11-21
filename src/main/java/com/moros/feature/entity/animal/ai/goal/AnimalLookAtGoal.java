package com.moros.feature.entity.animal.ai.goal;

import java.util.EnumSet;

import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.panic.PanicHandler;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

public class AnimalLookAtGoal extends Goal {
    private static final float LOOK_CHANCE = 0.02F;
    private static final int LOOK_DURATION_TICKS = 40;

    protected final Mob mob;
    private LivingEntity lookAt;
    private final Class<? extends LivingEntity> lookAtType;
    private final float lookDistance;
    private final boolean horizontalOnly;
    private int lookTimer;
    private final TargetingConditions targetingConditions;
    
    public AnimalLookAtGoal(Mob mob, Class<? extends LivingEntity> lookAtType, float lookDistance) {
        this(mob, lookAtType, lookDistance, false);
    }

    public AnimalLookAtGoal(Mob mob, Class<? extends LivingEntity> lookAtType, float lookDistance, boolean horizontalOnly) {
        this.mob = mob;
        this.lookAtType = lookAtType;
        this.lookDistance = lookDistance;
        this.horizontalOnly = horizontalOnly;
        this.targetingConditions = lookAtType == Player.class ? 
            TargetingConditions.forNonCombat().range(lookDistance).selector(entity -> EntitySelector.notRiding(mob).test(entity)) : TargetingConditions.forNonCombat().range(lookDistance);
        this.setFlags(EnumSet.of(Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (PanicHandler.isPanicking(this.mob) || FearHandler.isAfraid(this.mob)) {
            return false;
        }
        if (this.mob.getRandom().nextFloat() >= LOOK_CHANCE) {
            return false;
        }
        this.lookAt = findNearestEntity(this.mob, this.lookAtType, this.targetingConditions, this.lookDistance);
        return this.lookAt != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (PanicHandler.isPanicking(this.mob) || FearHandler.isAfraid(this.mob) || this.lookAt.isRemoved() || !this.lookAt.isAlive()) {
            return false;
        }
        if (this.mob.distanceToSqr(this.lookAt) > this.lookDistance * this.lookDistance) {
            return false;
        }
        return this.lookTimer > 0;
    }

    @Override
    public void start() {
        this.lookTimer = LOOK_DURATION_TICKS + this.mob.getRandom().nextInt(LOOK_DURATION_TICKS);
    }

    @Override
    public void stop() {
        this.lookAt = null;
    }

    @Override
    public void tick() {
        this.lookTimer--;
        double eyeY = this.horizontalOnly ? this.mob.getEyeY() : this.lookAt.getEyeY();
        this.mob.getLookControl().setLookAt(this.lookAt.getX(), eyeY, this.lookAt.getZ());
    }
    
    private static LivingEntity findNearestEntity(Mob mob, Class<? extends LivingEntity> entityClass, TargetingConditions targetingConditions, float radius) {
        LivingEntity nearestEntity;
        if (entityClass == Player.class) {
            nearestEntity = mob.level().getNearestPlayer(targetingConditions, mob, mob.getX(), mob.getEyeY(), mob.getZ());
        }
        else {
            nearestEntity = mob.level().getNearestEntity(mob.level().getEntitiesOfClass(entityClass, mob.getBoundingBox().inflate(radius, 3.0D, radius), entity -> true), targetingConditions, mob, mob.getX(), mob.getEyeY(), mob.getZ());
        }
        return nearestEntity;
    }
}
