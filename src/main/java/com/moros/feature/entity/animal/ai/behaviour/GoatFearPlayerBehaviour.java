package com.moros.feature.entity.animal.ai.behaviour;

import com.google.common.collect.ImmutableMap;
import com.moros.config.FearConfig;
import com.moros.config.ModConfig;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.ai.AnimalFleeNavigator;
import com.moros.feature.entity.animal.fear.FearType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;

public class GoatFearPlayerBehaviour extends Behavior<Goat> {
    private static final float ATTACK_DAMAGE = 4.0F;
    private static final double ATTACK_RANGE = 4.0D;
    private static final double ATTACK_KNOCKBACK = 4.0D;
    private static final float ATTACK_CHARGE_SPEED = 3.0F;
    private static final int PATH_INTERVAL_TICKS = 10;
    private static final int FLEE_CLOSE_ENOUGH_DISTANCE = 3;
    private static final int COUNTER_CLOSE_ENOUGH_DISTANCE = 1;

    private Player target;
    private int pathCooldown = 0;
    private int counterAttackTimer = 0;
    private boolean isCounterAttacking = false;
    private int lastHandledHurtTime = 0;

    public GoatFearPlayerBehaviour() {
        super(ImmutableMap.of(MemoryModuleType.AVOID_TARGET, MemoryStatus.VALUE_PRESENT));
    }

    @Override
    protected boolean timedOut(long gameTime) {
        return false;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Goat mob) {
        return FearHandler.isAfraidOf(mob, FearType.PLAYER);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Goat mob, long gameTime) {
        return FearHandler.isAfraidOf(mob, FearType.PLAYER);
    }

    @Override
    protected void start(ServerLevel level, Goat mob, long gameTime) {
        updateTarget(mob);
        FearHandler.playFearSound(mob);
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mob.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        mob.getBrain().eraseMemory(MemoryModuleType.RAM_TARGET);
        mob.getNavigation().stop();
        if (mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.broadcastEntityEvent(mob, EntityEvent.END_RAM);
        }
    }

    @Override
    protected void stop(ServerLevel level, Goat mob, long gameTime) {
        this.target = null;
        this.pathCooldown = 0;
        if (this.isCounterAttacking) {
            this.stopCounterAttack(mob);
        }
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    @Override
    protected void tick(ServerLevel level, Goat mob, long gameTime) {
        if (FearHandler.wasAttackedSince(mob, this.lastHandledHurtTime)) {
            this.lastHandledHurtTime = mob.getLastHurtByMobTimestamp();
            updateTarget(mob);
            this.pathCooldown = 0;
            mob.getNavigation().stop();
            if (shouldCounterAttack(mob)) {
                startCounterAttack(mob);
            }
        }
        if (this.isCounterAttacking) {
            this.tickCounterAttack(mob);
            if (this.counterAttackTimer <= ModConfig.get().fear.goat.counterAttackDurationTicks) {
                return;
            }
            this.stopCounterAttack(mob);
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

    private void updateTarget(Goat mob) {
        LivingEntity threat = mob.getBrain().getMemory(MemoryModuleType.AVOID_TARGET).orElse(null);
        if (!(threat instanceof Player player)) {
            return;
        }
        this.target = player;
    }

    private boolean shouldCounterAttack(Goat mob) {
        FearConfig.Goat config = ModConfig.get().fear.goat;
        return config.counterAttack && !this.isCounterAttacking && !mob.isBaby() && mob.getRandom().nextFloat() < config.counterAttackChance;
    }

    private void startCounterAttack(Goat mob) {
        this.counterAttackTimer = 0;
        this.isCounterAttacking = true;
        mob.playSound(SoundEvents.GOAT_PREPARE_RAM, 1.0F, 1.0F);
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.broadcastEntityEvent(mob, EntityEvent.START_RAM);
        }
    }

    private void tickCounterAttack(Goat mob) {
        if (!mob.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET) || mob.tickCount % PATH_INTERVAL_TICKS == 0) {
            mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, ATTACK_CHARGE_SPEED, COUNTER_CLOSE_ENOUGH_DISTANCE));
        }
        mob.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(this.target, true));
        mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        if (mob.distanceToSqr(this.target) <= ATTACK_RANGE) {
            this.executeCounterAttack(mob);
            this.stopCounterAttack(mob);
            return;
        }
        this.counterAttackTimer++;
    }

    private void stopCounterAttack(Goat mob) {
        this.isCounterAttacking = false;
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mob.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        if (mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.broadcastEntityEvent(mob, EntityEvent.END_RAM);
        }
    }

    private void executeCounterAttack(Goat mob) {
        this.target.hurt(mob.damageSources().mobAttack(mob), ATTACK_DAMAGE);
        this.target.knockback(ATTACK_KNOCKBACK, -(this.target.getX() - mob.getX()), -(this.target.getZ() - mob.getZ()));
        mob.playSound(SoundEvents.GOAT_RAM_IMPACT, 1.0F, 1.0F);
    }
}
