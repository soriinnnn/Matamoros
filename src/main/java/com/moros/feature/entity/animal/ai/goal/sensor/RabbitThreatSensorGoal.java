package com.moros.feature.entity.animal.ai.goal.sensor;

import com.moros.feature.entity.animal.fear.ThreatSensorGoal;
import net.minecraft.world.entity.animal.Rabbit;

public class RabbitThreatSensorGoal extends ThreatSensorGoal {
    private final Rabbit rabbit;

    public RabbitThreatSensorGoal(Rabbit rabbit) {
        super(rabbit);
        this.rabbit = rabbit;
    }

    @Override
    public boolean canUse() {
        return this.rabbit.getVariant() != Rabbit.Variant.EVIL && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return this.rabbit.getVariant() != Rabbit.Variant.EVIL && super.canContinueToUse();
    }
}
