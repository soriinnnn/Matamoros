package com.moros.feature.animal.fear.sensor;

import net.minecraft.world.entity.animal.Wolf;

public class WolfThreatSensorGoal extends AnimalThreatSensorGoal {
    private final Wolf wolf;

    public WolfThreatSensorGoal(Wolf mob) {
        super(mob);
        this.wolf = mob;
    }

    @Override
    public void doTick() {
        if (this.wolf.isTame() && this.threat == null) {
            return;
        }
        super.doTick();
        if (this.threat != null) {
            this.wolf.startPersistentAngerTimer();
        } 
        else if (this.wolf.getTarget() == null && this.wolf.isAngry()) {
            this.wolf.stopBeingAngry();
        }
    }
}
