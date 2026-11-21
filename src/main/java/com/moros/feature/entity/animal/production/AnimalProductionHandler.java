package com.moros.feature.entity.animal.production;

import com.moros.feature.entity.animal.health.AnimalHealthHandler;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.gameevent.GameEvent;

public final class AnimalProductionHandler
{
    private AnimalProductionHandler() {}

    public static int tick(Animal animal, int currentTimer, ItemLike item, int minInterval, int maxInterval) {
        if (animal.level().isClientSide() || !animal.isAlive() || animal.isBaby() || AnimalHealthHandler.isIll(animal)) {
            return currentTimer;
        }
        if (currentTimer > 0) {
            return currentTimer - 1;
        }
        float pitch = (animal.getRandom().nextFloat() - animal.getRandom().nextFloat()) * 0.2F + 1.0F;
        animal.playSound(SoundEvents.CHICKEN_EGG, 1.0F, pitch);
        animal.spawnAtLocation(item);
        animal.gameEvent(GameEvent.ENTITY_PLACE);
        return getNextInterval(animal.getRandom(), minInterval, maxInterval);
    }

    public static int getNextInterval(RandomSource random, int min, int max) {
        int diff = Math.max(1, max - min + 1);
        return min + random.nextInt(diff);
    }
}
