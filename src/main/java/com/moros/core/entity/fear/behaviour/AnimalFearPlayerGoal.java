package com.moros.core.entity.fear.behaviour;

import com.moros.core.entity.fear.FearHelper;
import com.moros.core.entity.fear.FearType;
import com.moros.core.entity.fear.FleePathHelper;
import com.moros.core.entity.fear.sensor.ThreatSensor;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;

public class AnimalFearPlayerGoal extends Goal {
    private static final int PATH_INTERVAL_TICKS = 10;

    protected final PathfinderMob mob;
    private final ThreatSensor sensor;
    
    private Player target;
    private int pathCooldown = 0;
    private int lastHandledHurtTime = 0;

    public AnimalFearPlayerGoal(PathfinderMob mob, ThreatSensor sensor) {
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
        FearHelper.playFearSound(this.mob);
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.target = null;
        this.pathCooldown = 0;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (FearHelper.wasAttackedSince(mob, this.lastHandledHurtTime)) {
            this.lastHandledHurtTime = mob.getLastHurtByMobTimestamp();
            updateTarget();
            this.pathCooldown = 0;
            this.mob.getNavigation().stop();
        }
        if (this.pathCooldown > 0) {
            this.pathCooldown--;
        }
        if (!this.mob.getNavigation().isDone() || (!this.mob.onGround() && !this.mob.isInWater())) {
            return;
        }
        Path path = null;
        if (this.pathCooldown <= 0) {
            this.pathCooldown = mob.getRandom().nextInt(PATH_INTERVAL_TICKS) + PATH_INTERVAL_TICKS;
            path = FleePathHelper.findSmartFleePath(this.mob, this.target.position());
        }
        if (path == null) {
            path = FleePathHelper.findSimpleFleePath(this.mob, this.target.position());
        }
        FleePathHelper.moveToPath(this.mob, path, FearHelper.getFleeSpeed(this.mob));
    }

    private void updateTarget() {
        LivingEntity threat = this.sensor.getThreat();
        if (!(threat instanceof Player player)) {
            return;
        }
        this.target = player;
    }
}
