package com.moros.animal.ai.goal;

import com.moros.animal.fear.FearHandler;
import com.moros.animal.ai.goal.sensor.AnimalThreatSensorGoal;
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
        ((Rabbit) this.mob).setSpeedModifier(FearHandler.getFleeSpeed(this.mob));
        super.tick();
    }
}
