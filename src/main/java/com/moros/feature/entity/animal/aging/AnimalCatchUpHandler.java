package com.moros.feature.entity.animal.aging;

import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.level.entity.EntityTypeTest;

public final class AnimalCatchUpHandler {
    private AnimalCatchUpHandler() {}
    
    public static void onTick(AgeableMob mob, long lastTick) {
        if (lastTick <= 0 || !ModConfig.get().world.catchUp.animals.enabled) {
            return;
        }
        long elapsedTicks = mob.level().getGameTime() - lastTick;
        long minTicks = TimeHelper.secondsToTicks(ModConfig.get().world.catchUp.animals.minSeconds);
        if (elapsedTicks < minTicks) {
            return;
        }
        long maxTicks = TimeHelper.daysToTicks(ModConfig.get().world.catchUp.animals.maxDays);
        AnimalCatchUpHandler.applyCatchUp(mob, Math.min(elapsedTicks, maxTicks));
    }

    public static void onPlayerSleep(ServerLevel level, long sleepTime) {
        if (!ModConfig.get().world.catchUp.animals.enabled) {
            return;
        }
        for (AgeableMob mob : level.getEntities(EntityTypeTest.forClass(AgeableMob.class), mob -> true)) {
            applyCatchUp(mob, sleepTime);
        }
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
