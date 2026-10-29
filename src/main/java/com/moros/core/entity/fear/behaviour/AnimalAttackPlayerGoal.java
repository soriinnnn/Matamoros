package com.moros.core.entity.fear.behaviour;

import com.moros.core.entity.fear.FearHelper;
import com.moros.core.entity.fear.FearType;
import com.moros.core.entity.fear.sensor.ThreatSensor;
import com.moros.core.entity.tame.TameHelper;
import java.util.EnumSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

public class AnimalAttackPlayerGoal extends Goal {
    private static final int PATH_INTERVAL_TICKS = 10;
    private static final int ATTACK_INTERVAL_TICKS = 10;

    protected final PathfinderMob mob;
    private final ThreatSensor sensor;

    private Player target;
    private int attackCooldown = 0;
    private int lastHandledHurtTime = 0;

    public AnimalAttackPlayerGoal(PathfinderMob mob, ThreatSensor sensor) {
        this.mob = mob;
        this.sensor = sensor;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.sensor.hasThreat() && FearHelper.isAfraidOf(mob, FearType.PLAYER);
    }

    @Override
    public boolean canContinueToUse() {
        return this.sensor.hasThreat() && FearHelper.isAfraidOf(mob, FearType.PLAYER);
    }

    @Override
    public void start() {
        updateTarget();
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.target = null;
        this.attackCooldown = 0;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (FearHelper.wasAttackedSince(mob, this.lastHandledHurtTime)) {
            updateTarget();
            this.lastHandledHurtTime = mob.getLastHurtByMobTimestamp();
        }
        this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        if (this.mob.getNavigation().isDone() || this.mob.tickCount % PATH_INTERVAL_TICKS == 0) {
            this.mob.getNavigation().moveTo(this.target, FearHelper.getFleeSpeed(this.mob));
        }
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.attackCooldown <= 0 && this.mob.isWithinMeleeAttackRange(this.target) && this.mob.getSensing().hasLineOfSight(this.target)) {
            this.attackCooldown = ATTACK_INTERVAL_TICKS;
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(this.target);
        }
    }

    private void updateTarget() {
        LivingEntity threat = this.sensor.getThreat();
        if (!(threat instanceof Player player)) {
            this.target = null;
            return;
        }
        this.target = player;
    }
}
