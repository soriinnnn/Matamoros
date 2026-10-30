package com.moros.core.entity.eat;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class EatBlockGoal extends Goal {
    private static final int EAT_CHANCE = 512;
    private static final int EAT_DURATION_TICKS = 40;
    private static final int CONSUME_TICK = 4;
    private static final int MIN_COOLDOWN = 200;
    private static final int RANDOM_COOLDOWN_RANGE = 800;

    private final PathfinderMob mob;
    private BlockPos targetPos;
    private int eatTicks = 0;
    private int cooldown = MIN_COOLDOWN;

    public EatBlockGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!EatHelper.canEat(this.mob)) {
            return false;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (this.mob.getRandom().nextInt(EAT_CHANCE) != 0) {
            return false;
        }
        this.findTarget();
        return this.targetPos != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (!EatHelper.canEat(this.mob) || this.eatTicks <= 0) {
            return false;
        }
        return EatHelper.isEdibleFor(this.mob, this.mob.level(), this.targetPos);
    }

    @Override
    public void start() {
        this.eatTicks = EAT_DURATION_TICKS;
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.targetPos = null;
        this.eatTicks = 0;
        this.cooldown = MIN_COOLDOWN + this.mob.getRandom().nextInt(RANDOM_COOLDOWN_RANGE);
    }

    @Override
    public void tick() {
        this.mob.getLookControl().setLookAt(this.targetPos.getX() + 0.5D, this.targetPos.getY(), this.targetPos.getZ() + 0.5D);
        if (this.eatTicks > 0) {
            this.eatTicks--;
        }
        if (this.eatTicks == CONSUME_TICK) {
            this.consumeTarget();
        }
    }

    private void findTarget() {
        Level level = this.mob.level();
        BlockPos center = this.mob.blockPosition();
        if (this.checkPos(center, level) || this.checkPos(center.below(), level)) {
            return;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos pos = center.relative(direction);
            if (this.checkPos(pos, level) || this.checkPos(pos.below(), level)) {
                return;
            }
        }
    }

    private boolean checkPos(BlockPos pos, Level level) {
        if (EatHelper.isEdibleFor(this.mob, level, pos)) {
            this.targetPos = pos;
            return true;
        }
        return false;
    }

    private void consumeTarget() {
        Level level = this.mob.level();
        BlockState state = level.getBlockState(this.targetPos);
        EdibleBlock edible = EatHelper.getEdibleBlock(this.mob, level, this.targetPos, state);
        if (edible != null) {
            edible.consume(level, this.targetPos, state);
            EatHelper.applyEatEffects(this.mob, EatHelper.getEatSound(this.mob), this.targetPos);
        }
    }
}
