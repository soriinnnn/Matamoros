package com.moros.feature.animal.fear.sensor;

import net.minecraft.world.entity.animal.Rabbit;

public class RabbitThreatSensorGoal extends AnimalThreatSensorGoal {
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
