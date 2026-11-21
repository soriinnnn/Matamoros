package com.moros.feature.entity.animal.ai.behaviour;

import com.google.common.collect.ImmutableMap;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.ai.AnimalFleeNavigator;
import com.moros.feature.entity.animal.fear.FearType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;

public class CamelFearPlayerBehaviour extends Behavior<Camel> {
    private static final int PATH_INTERVAL_TICKS = 10;
    private static final int FLEE_CLOSE_ENOUGH_DISTANCE = 3;

    private Player target;
    private int pathCooldown = 0;
    private int lastHandledHurtTime = 0;

    public CamelFearPlayerBehaviour() {
        super(ImmutableMap.of(MemoryModuleType.AVOID_TARGET, MemoryStatus.VALUE_PRESENT));
    }

    @Override
    protected boolean timedOut(long gameTime) {
        return false;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Camel mob) {
        return FearHandler.isAfraidOf(mob, FearType.PLAYER);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Camel mob, long gameTime) {
        return FearHandler.isAfraidOf(mob, FearType.PLAYER);
    }

    @Override
    protected void start(ServerLevel level, Camel mob, long gameTime) {
        updateTarget(mob);
        FearHandler.playFearSound(mob);
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mob.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        mob.getNavigation().stop();
        if (mob.isCamelSitting()) {
            mob.standUp();
        }
    }

    @Override
    protected void stop(ServerLevel level, Camel mob, long gameTime) {
        this.target = null;
        this.pathCooldown = 0;
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    @Override
    protected void tick(ServerLevel level, Camel mob, long gameTime) {
        if (mob.refuseToMove()) {
            return;
        }
        if (FearHandler.wasAttackedSince(mob, this.lastHandledHurtTime)) {
            this.lastHandledHurtTime = mob.getLastHurtByMobTimestamp();
            updateTarget(mob);
            this.pathCooldown = 0;
            mob.getNavigation().stop();
        }
        if (this.pathCooldown > 0) {
            this.pathCooldown--;
        }
        if (!mob.getNavigation().isDone() || (!mob.onGround() && !mob.isInWater())) {
            return;
        }
        BlockPos targetPos = null;
        if (this.pathCooldown <= 0) {
            this.pathCooldown = mob.getRandom().nextInt(PATH_INTERVAL_TICKS) + PATH_INTERVAL_TICKS;
            Path path = AnimalFleeNavigator.findSmartFleePath(mob, this.target.position());
            targetPos = path != null ? path.getTarget() : null;
        }
        if (targetPos == null) {
            targetPos = AnimalFleeNavigator.findSimpleFleeBlockPos(mob, this.target.position());
        }
        if (targetPos != null) {
            mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(targetPos, FearHandler.getFleeSpeed(mob), FLEE_CLOSE_ENOUGH_DISTANCE));
        }
    }

    private void updateTarget(Camel mob) {
        LivingEntity threat = mob.getBrain().getMemory(MemoryModuleType.AVOID_TARGET).orElse(null);
        if (!(threat instanceof Player player)) {
            return;
        }
        this.target = player;
    }
}
