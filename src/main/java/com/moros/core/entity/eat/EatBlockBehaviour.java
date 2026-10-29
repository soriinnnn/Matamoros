package com.moros.core.entity.eat;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class EatBlockBehaviour extends Behavior<PathfinderMob> {
    private static final int EAT_CHANCE = 256;
    private static final int EAT_DURATION_TICKS = 40;
    private static final int CONSUME_TICK = 4;
    private static final int MIN_COOLDOWN = 200;
    private static final int RANDOM_COOLDOWN_RANGE = 800;

    private BlockPos targetPos;
    private int eatTicks = 0;
    private int cooldown = MIN_COOLDOWN;

    public EatBlockBehaviour() {
        super(ImmutableMap.of(), EAT_DURATION_TICKS);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob mob) {
        if (!EatHelper.canEat(mob)) {
            return false;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (mob.getRandom().nextInt(EAT_CHANCE) != 0) {
            return false;
        }
        this.findTarget(mob, level);
        return this.targetPos != null;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, PathfinderMob mob, long gameTime) {
        if (!EatHelper.canEat(mob) || this.eatTicks <= 0) {
            return false;
        }
        return EatHelper.isEdibleFor(mob, level, this.targetPos);
    }

    @Override
    protected void start(ServerLevel level, PathfinderMob mob, long gameTime) {
        this.eatTicks = EAT_DURATION_TICKS;
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mob.getNavigation().stop();
    }

    @Override
    protected void stop(ServerLevel level, PathfinderMob mob, long gameTime) {
        this.targetPos = null;
        this.eatTicks = 0;
        this.cooldown = MIN_COOLDOWN + mob.getRandom().nextInt(RANDOM_COOLDOWN_RANGE);
        mob.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
    }

    @Override
    protected void tick(ServerLevel level, PathfinderMob mob, long gameTime) {
        mob.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(this.targetPos));
        if (this.eatTicks > 0) {
            this.eatTicks--;
        }
        if (this.eatTicks == CONSUME_TICK) {
            this.consumeTarget(mob, level);
        }
    }

    private void findTarget(PathfinderMob mob, Level level) {
        BlockPos center = mob.blockPosition();
        if (this.checkPos(mob, center, level) || this.checkPos(mob, center.below(), level)) {
            return;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos pos = center.relative(direction);
            if (this.checkPos(mob, pos, level) || this.checkPos(mob, pos.below(), level)) {
                return;
            }
        }
    }

    private boolean checkPos(PathfinderMob mob, BlockPos pos, Level level) {
        if (EatHelper.isEdibleFor(mob, level, pos)) {
            this.targetPos = pos;
            return true;
        }
        return false;
    }

    private void consumeTarget(PathfinderMob mob, Level level) {
        if (this.targetPos == null) {
            return;
        }
        BlockState state = level.getBlockState(this.targetPos);
        EdibleBlock edible = EatHelper.getEdibleBlock(mob, level, this.targetPos, state);
        if (edible != null) {
            edible.consume(level, this.targetPos, state);
            EatHelper.applyEatEffects(mob, EatHelper.getEatSound(mob), this.targetPos);
        }
    }
}
