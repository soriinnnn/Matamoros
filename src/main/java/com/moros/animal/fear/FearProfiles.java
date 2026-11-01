package com.moros.animal.fear;

import com.moros.config.ModConfig;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;

public final class FearProfiles {
    private static final Map<EntityType<?>, FearProfile> PROFILES = new IdentityHashMap<>();
    private static final FearProfile DEFAULT_PROFILE = new FearProfile(
        () -> 16.0F,
        () -> 8.0F,
        () -> 1.8F,
        FearProfile.DEFAULT_FEARS,
        Set.of()
    );

    static {
        register(EntityType.COW, () -> ModConfig.get().fear.cow.detectionDistance, () -> ModConfig.get().fear.cow.sneakDetectionDistance, () -> ModConfig.get().fear.cow.fleeSpeedModifier, FearProfile.PREY_FEARS);
        register(EntityType.MOOSHROOM, () -> ModConfig.get().fear.cow.detectionDistance, () -> ModConfig.get().fear.cow.sneakDetectionDistance, () -> ModConfig.get().fear.cow.fleeSpeedModifier, FearProfile.PREY_FEARS);
        register(EntityType.SHEEP, () -> ModConfig.get().fear.sheep.detectionDistance, () -> ModConfig.get().fear.sheep.sneakDetectionDistance, () -> ModConfig.get().fear.sheep.fleeSpeedModifier, FearProfile.PREY_FEARS);
        register(EntityType.PIG, () -> ModConfig.get().fear.pig.detectionDistance, () -> ModConfig.get().fear.pig.sneakDetectionDistance, () -> ModConfig.get().fear.pig.fleeSpeedModifier, FearProfile.PREY_FEARS);
        register(EntityType.CHICKEN, () -> ModConfig.get().fear.chicken.detectionDistance, () -> ModConfig.get().fear.chicken.sneakDetectionDistance, () -> ModConfig.get().fear.chicken.fleeSpeedModifier, FearProfile.PREY_FEARS);
        register(EntityType.RABBIT, () -> ModConfig.get().fear.rabbit.detectionDistance, () -> ModConfig.get().fear.rabbit.sneakDetectionDistance, () -> ModConfig.get().fear.rabbit.fleeSpeedModifier, FearProfile.PREY_FEARS);
        register(EntityType.GOAT, () -> ModConfig.get().fear.goat.detectionDistance, () -> ModConfig.get().fear.goat.sneakDetectionDistance, () -> ModConfig.get().fear.goat.fleeSpeedModifier, FearProfile.PREY_FEARS);
        register(EntityType.HORSE, () -> ModConfig.get().fear.horse.detectionDistance, () -> ModConfig.get().fear.horse.sneakDetectionDistance, () -> ModConfig.get().fear.horse.fleeSpeedModifier, FearProfile.DEFAULT_FEARS);
        register(EntityType.DONKEY, () -> ModConfig.get().fear.horse.detectionDistance, () -> ModConfig.get().fear.horse.sneakDetectionDistance, () -> ModConfig.get().fear.horse.fleeSpeedModifier, FearProfile.DEFAULT_FEARS);
        register(EntityType.MULE, () -> ModConfig.get().fear.horse.detectionDistance, () -> ModConfig.get().fear.horse.sneakDetectionDistance, () -> ModConfig.get().fear.horse.fleeSpeedModifier, FearProfile.DEFAULT_FEARS);
        register(EntityType.LLAMA, () -> ModConfig.get().fear.horse.detectionDistance, () -> ModConfig.get().fear.horse.sneakDetectionDistance, () -> ModConfig.get().fear.horse.fleeSpeedModifier, FearProfile.DEFAULT_FEARS);
        register(EntityType.CAMEL, () -> ModConfig.get().fear.camel.detectionDistance, () -> ModConfig.get().fear.camel.sneakDetectionDistance, () -> ModConfig.get().fear.camel.fleeSpeedModifier, FearProfile.DEFAULT_FEARS);
        register(EntityType.CAT, () -> ModConfig.get().fear.cat.detectionDistance, () -> ModConfig.get().fear.cat.sneakDetectionDistance, () -> ModConfig.get().fear.cat.fleeSpeedModifier, FearProfile.DEFAULT_FEARS);
        register(EntityType.OCELOT, () -> ModConfig.get().fear.ocelot.detectionDistance, () -> ModConfig.get().fear.ocelot.sneakDetectionDistance, () -> ModConfig.get().fear.ocelot.fleeSpeedModifier, FearProfile.DEFAULT_FEARS);
        register(EntityType.WOLF, () -> ModConfig.get().fear.wolf.detectionDistance, () -> ModConfig.get().fear.wolf.sneakDetectionDistance, () -> ModConfig.get().fear.wolf.speedModifier, FearProfile.DEFAULT_FEARS);
    }

    private FearProfiles() {}

    public static void register(EntityType<?> type, Supplier<Float> detection, Supplier<Float> sneakDetection, Supplier<Float> fleeSpeed, Set<FearType> fears) {
        register(type, detection, sneakDetection, fleeSpeed, fears, Set.of());
    }

    public static void register(EntityType<?> type, Supplier<Float> detection, Supplier<Float> sneakDetection, Supplier<Float> fleeSpeed, Set<FearType> fears, Set<EntityType<?>> specificFears) {
        PROFILES.put(type, new FearProfile(detection, sneakDetection, fleeSpeed, fears, specificFears));
    }

    public static FearProfile getProfile(EntityType<?> type) {
        return PROFILES.getOrDefault(type, DEFAULT_PROFILE);
    }
}
