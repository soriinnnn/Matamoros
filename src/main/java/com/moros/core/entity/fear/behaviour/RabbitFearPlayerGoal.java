package com.moros.core.entity.fear.behaviour;

import com.moros.core.entity.fear.FearHelper;
import com.moros.core.entity.fear.sensor.AnimalThreatSensorGoal;
import net.minecraft.world.entity.animal.Rabbit;

public class RabbitFearPlayerGoal extends AnimalFearPlayerGoal {
    public RabbitFearPlayerGoal(Rabbit rabbit, AnimalThreatSensorGoal sensor) {
        super(rabbit, sensor);
    }
    
    @Override
    public void stop() {
        super.stop();
        ((Rabbit) this.mob).setSpeedModifier(0.0D);
    }
    
    @Override
    public void tick() {
        ((Rabbit) this.mob).setSpeedModifier(FearHelper.getFleeSpeed(this.mob));
        super.tick();
    }
}