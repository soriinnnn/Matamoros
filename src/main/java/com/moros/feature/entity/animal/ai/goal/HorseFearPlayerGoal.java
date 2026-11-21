package com.moros.feature.entity.animal.ai.goal;

import com.moros.feature.entity.animal.fear.ThreatSensor;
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
