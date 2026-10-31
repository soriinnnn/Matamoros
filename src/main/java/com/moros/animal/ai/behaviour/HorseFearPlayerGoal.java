package com.moros.animal.ai.behaviour;

import com.moros.animal.ai.sensor.ThreatSensor;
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
