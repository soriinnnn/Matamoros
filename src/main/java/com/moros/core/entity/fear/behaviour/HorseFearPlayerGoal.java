package com.moros.core.entity.fear.behaviour;

import com.moros.core.entity.fear.sensor.ThreatSensor;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

public class HorseFearPlayerGoal extends AnimalFearPlayerGoal {
    public HorseFearPlayerGoal(AbstractHorse horse, ThreatSensor sensor) {
        super(horse, sensor);
    }

    @Override
    public void start() {
        super.start();
        ((AbstractHorse) this.mob).standIfPossible();
    }
}
