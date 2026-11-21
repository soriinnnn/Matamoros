package com.moros.feature.entity.animal.ai.goal;

import java.util.EnumSet;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.panic.PanicHandler;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class AnimalRandomStrollGoal extends Goal {
    public static final int STROLL_CHANCE = 128;
    public static final int MAX_NO_ACTION_TIME = 100;
    public static final int STROLL_XZ_RANGE = 10;
    public static final int STROLL_Y_RANGE = 7;
    public static final int WATER_ESCAPE_XZ_RANGE = 15;
    public static final int WATER_ESCAPE_Y_RANGE = 7;
    public static final float WATER_AVOID_FALLBACK_PROBABILITY = 0.001F;

    protected final PathfinderMob mob;
    private final double speedModifier;
    private Vec3 targetPos;

    public AnimalRandomStrollGoal(PathfinderMob mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (PanicHandler.isPanicking(this.mob) || FearHandler.isAfraid(this.mob) || this.mob.hasControllingPassenger()) {
            return false;
        }
        if (this.mob.getNoActionTime() >= MAX_NO_ACTION_TIME || this.mob.getRandom().nextInt(STROLL_CHANCE) != 0) {
            return false;
        }
        this.targetPos = findStrollPosition(this.mob);
        return this.targetPos != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.getNavigation().isDone() && !this.mob.hasControllingPassenger() && !PanicHandler.isPanicking(this.mob) && !FearHandler.isAfraid(this.mob);
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(this.targetPos.x, this.targetPos.y, this.targetPos.z, this.speedModifier);
    }
    
    @Override
    public void stop() {
        this.targetPos = null;
    }
    
    private static Vec3 findStrollPosition(PathfinderMob mob) {
        if (mob.isInWaterOrBubble()) {
            Vec3 pos = LandRandomPos.getPos(mob, WATER_ESCAPE_XZ_RANGE, WATER_ESCAPE_Y_RANGE);
            return pos != null ? pos : DefaultRandomPos.getPos(mob, STROLL_XZ_RANGE, STROLL_Y_RANGE);
        }
        if (mob.getRandom().nextFloat() >= WATER_AVOID_FALLBACK_PROBABILITY) {
            Vec3 pos = LandRandomPos.getPos(mob, STROLL_XZ_RANGE, STROLL_Y_RANGE);
            if (pos != null) {
                return pos;
            }
        }
        return DefaultRandomPos.getPos(mob, STROLL_XZ_RANGE, STROLL_Y_RANGE);
    }
}
