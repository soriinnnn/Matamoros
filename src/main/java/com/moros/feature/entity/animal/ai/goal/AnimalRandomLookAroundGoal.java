package com.moros.feature.entity.animal.ai.goal;

import java.util.EnumSet;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.panic.PanicHandler;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public class AnimalRandomLookAroundGoal extends Goal {
    private static final float LOOK_CHANCE = 0.02F;
    private static final int LOOK_DURATION_TICKS = 20;

    protected final Mob mob;
    private double offsetX;
    private double offsetZ;
    private int lookTimer;

    public AnimalRandomLookAroundGoal(Mob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.mob.getRandom().nextFloat() < LOOK_CHANCE;
    }

    @Override
    public boolean canContinueToUse() {
        if (PanicHandler.isPanicking(this.mob) || FearHandler.isAfraid(this.mob)) {
            return false;
        }
        return this.lookTimer >= 0;
    }

    @Override
    public void start() {
        this.lookTimer = LOOK_DURATION_TICKS + this.mob.getRandom().nextInt(LOOK_DURATION_TICKS);
        double angle = Math.PI * 2.0D * this.mob.getRandom().nextDouble();
        this.offsetX = Math.cos(angle);
        this.offsetZ = Math.sin(angle);
    }

    @Override
    public void tick() {
        this.lookTimer--;
        this.mob.getLookControl().setLookAt(this.mob.getX() + this.offsetX, this.mob.getEyeY(), this.mob.getZ() + this.offsetZ);
    }
}
