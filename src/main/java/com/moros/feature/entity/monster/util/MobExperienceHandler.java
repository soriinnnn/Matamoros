package com.moros.feature.entity.monster.util;

import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;

public final class MobExperienceHandler {
    private static final int DEFAULT_HOSTILE_XP = 10;
    private static final int[] SLIME_XP = {5, 10, 25};
    private static final int[] MAGMA_CUBE_XP = {10, 25, 50};

    private static final Map<EntityType<?>, Integer> ENTITY_XP = Map.ofEntries(
        Map.entry(EntityType.PHANTOM, 10),
        Map.entry(EntityType.ZOGLIN, 10),
        Map.entry(EntityType.CAVE_SPIDER, 25),
        Map.entry(EntityType.GUARDIAN, 25),
        Map.entry(EntityType.SHULKER, 25),
        Map.entry(EntityType.BLAZE, 50),
        Map.entry(EntityType.WITHER_SKELETON, 50),
        Map.entry(EntityType.ENDERMAN, 50),
        Map.entry(EntityType.WITCH, 50),
        Map.entry(EntityType.VINDICATOR, 50),
        Map.entry(EntityType.BREEZE, 50),
        Map.entry(EntityType.GHAST, 50),
        Map.entry(EntityType.PIGLIN_BRUTE, 100),
        Map.entry(EntityType.EVOKER, 100),
        Map.entry(EntityType.IRON_GOLEM, 100),
        Map.entry(EntityType.RAVAGER, 200),
        Map.entry(EntityType.ELDER_GUARDIAN, 250),
        Map.entry(EntityType.WITHER, 500),
        Map.entry(EntityType.WARDEN, 500)
    );

    private MobExperienceHandler() {}

    public static int getExperienceReward(LivingEntity entity, int original) {
        if (entity instanceof Animal || entity instanceof WaterAnimal) {
            return original;
        }
        EntityType<?> type = entity.getType();
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (!id.getNamespace().equals("minecraft")) {
            return original;
        }
        if (type == EntityType.SLIME) {
            return getSlimeXp((Slime) entity, SLIME_XP);
        }
        if (type == EntityType.MAGMA_CUBE) {
            return getSlimeXp((MagmaCube) entity, MAGMA_CUBE_XP);
        }
        Integer mapped = ENTITY_XP.get(type);
        if (mapped != null) {
            return mapped;
        }
        if (entity instanceof Enemy) {
            return DEFAULT_HOSTILE_XP;
        }
        return original;
    }

    private static int getSlimeXp(Slime slime, int[] tiers) {
        int size = slime.getSize();
        if (size <= 1) {
            return tiers[0];
        }
        if (size == 2) {
            return tiers[1];
        }
        return tiers[2];
    }
}
