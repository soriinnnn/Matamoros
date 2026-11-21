package com.moros.feature.entity.animal.ai.goal.sensor;

import java.util.function.Function;
import com.moros.feature.entity.animal.panic.PanicHandler;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.PathfinderMob;

public class AnimalPanicSensorGoal extends SensorGoal<PathfinderMob> {
    public static final int SCAN_RATE_TICKS = 5;
    private final Function<PathfinderMob, TagKey<DamageType>> panicDamageTypes;

    public AnimalPanicSensorGoal(PathfinderMob mob) {
        this(mob, DamageTypeTags.PANIC_CAUSES);
    }

    public AnimalPanicSensorGoal(PathfinderMob mob, TagKey<DamageType> tagKey) {
        this(mob, pathfinderMob -> tagKey);
    }

    public AnimalPanicSensorGoal(PathfinderMob mob, Function<PathfinderMob, TagKey<DamageType>> function) {
        super(mob, SCAN_RATE_TICKS);
        this.panicDamageTypes = function;
    }
    
    @Override
    protected void doTick() {
        boolean shouldPanic = this.mob.getLastDamageSource() != null && this.mob.getLastDamageSource().is(this.panicDamageTypes.apply(this.mob));
        if (shouldPanic) {
            PanicHandler.setPanicking(this.mob, true);
        } 
        else if (PanicHandler.isPanicking(this.mob) && this.mob.getNavigation().isDone()) {
            PanicHandler.setPanicking(this.mob, false);
        }
    }
}
