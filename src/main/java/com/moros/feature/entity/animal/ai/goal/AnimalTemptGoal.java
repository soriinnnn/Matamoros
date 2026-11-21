package com.moros.feature.entity.animal.ai.goal;

import java.util.EnumSet;
import java.util.function.Predicate;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.panic.PanicHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AnimalTemptGoal extends Goal {
    public static final int PATH_INTERVAL_TICKS = 10;
    public static final int COOLDOWN_TICKS = 40;
    public static final double TEMPT_RANGE = 10.0D;
    public static final double STOP_DISTANCE_SQR = 6.25D;
    private static final TargetingConditions TEMPT_TARGETING = TargetingConditions.forNonCombat().range(TEMPT_RANGE).ignoreLineOfSight();

    protected final PathfinderMob mob;
    private final double speedModifier;
    private final Predicate<ItemStack> items;
    private final TargetingConditions targetingConditions;
    
    private Player target;
    private int cooldown;

    public AnimalTemptGoal(PathfinderMob mob, double speedModifier, Predicate<ItemStack> items) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.items = items;
        this.targetingConditions = TEMPT_TARGETING.copy().selector(this::shouldFollow);
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        this.target = this.mob.level().getNearestPlayer(this.targetingConditions, this.mob);
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !PanicHandler.isPanicking(this.mob) && !FearHandler.isAfraid(this.mob) && this.canUse();
    }

    @Override
    public void stop() {
        this.target = null;
        this.mob.getNavigation().stop();
        this.cooldown = COOLDOWN_TICKS;
    }

    @Override
    public void tick() {
        this.mob.getLookControl().setLookAt(this.target, (float) (this.mob.getMaxHeadYRot() + 20), (float) this.mob.getMaxHeadXRot());
        if (this.mob.distanceToSqr(this.target) < STOP_DISTANCE_SQR) {
            this.mob.getNavigation().stop();
            return;
        }
        if (this.mob.getNavigation().isDone() || this.mob.tickCount % PATH_INTERVAL_TICKS == 0) {
            this.mob.getNavigation().moveTo(this.target, this.speedModifier);
        }
    }

    private boolean shouldFollow(LivingEntity entity) {
        return this.items.test(entity.getMainHandItem()) || this.items.test(entity.getOffhandItem());
    }
}
