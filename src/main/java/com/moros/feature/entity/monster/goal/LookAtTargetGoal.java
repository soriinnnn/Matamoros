package com.moros.feature.entity.monster.goal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public class LookAtTargetGoal extends Goal {
    private final Mob mob;

    public LookAtTargetGoal(Mob mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        return this.mob.getTarget() != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.getTarget() != null;
    }

    @Override
    public void tick() {
        this.mob.getLookControl().setLookAt(this.mob.getTarget(), 30.0F, 30.0F);
    }
}
