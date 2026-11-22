package com.moros.feature.entity.animal.aging;

import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import net.minecraft.world.entity.AgeableMob;

public final class AnimalCatchUpHandler {
    private AnimalCatchUpHandler() {}
    
    public static void onTick(AgeableMob mob, long lastTick) {
        if (lastTick <= 0 || !ModConfig.get().animals.distantAnimalAging) {
            return;
        }
        long elapsedTicks = mob.level().getGameTime() - lastTick;
        long minTicks = TimeHelper.secondsToTicks(ModConfig.get().animals.minDistantAnimalCatchUpSeconds);
        if (elapsedTicks < minTicks) {
            return;
        }
        long maxTicks = TimeHelper.daysToTicks(ModConfig.get().animals.maxDistantAnimalCatchUpDays);
        AnimalCatchUpHandler.applyCatchUp(mob, Math.min(elapsedTicks, maxTicks));
    }

    private static void applyCatchUp(AgeableMob mob, long elapsedTicks) {
        int newAge = advanceAge(mob.getAge(), elapsedTicks);
        if (newAge != mob.getAge()) {
            mob.setAge(newAge);
        }
    }

    private static int advanceAge(int age, long elapsed) {
        if (age < 0) {
            return (int) Math.min(0, age + elapsed);
        }
        if (age > 0) {
            return (int) Math.max(0, age - elapsed);
        }
        return 0;
    }
}
