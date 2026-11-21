package com.moros.feature.entity.monster.goal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;

public class TargetAwareRandomLookAroundGoal extends RandomLookAroundGoal {
    private final Mob mob;

    public TargetAwareRandomLookAroundGoal(Mob mob) {
        super(mob);
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        if (this.mob.getTarget() != null) {
            return false;
        }
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (this.mob.getTarget() != null) {
            return false;
        }
        return super.canContinueToUse();
    }
}
