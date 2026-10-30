package com.moros.feature.animal.fear.behaviour;

import com.moros.feature.animal.fear.sensor.ThreatSensor;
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
