package com.moros.feature.player.attribute;

import com.moros.config.ModConfig;
import com.moros.config.PlayerConfig;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public final class PlayerAttributeHandler {
    private static final int MAX_HEALTH = 20;
    private static final int MAX_FOOD = 20;

    private PlayerAttributeHandler() {}

    public static float getMaxHealth(Player player) {
        if (player == null) {
            return MAX_HEALTH;
        }
        PlayerConfig.Scaling config = ModConfig.get().player.scaling;
        if (player.experienceLevel >= config.maxScalingLevel) {
            return MAX_HEALTH;
        }
        int tier = player.experienceLevel / config.levelsPerTier;
        return Math.min(MAX_HEALTH, config.baseMaxHealthAndFood + tier * config.pointsPerTier);
    }

    public static int getMaxFoodLevel(Player player) {
        if (player == null) {
            return MAX_FOOD;
        }
        PlayerConfig.Scaling config = ModConfig.get().player.scaling;
        if (player.experienceLevel >= config.maxScalingLevel) {
            return MAX_FOOD;
        }
        int tier = player.experienceLevel / config.levelsPerTier;
        return Math.min(MAX_FOOD, Math.round(config.baseMaxHealthAndFood + tier * config.pointsPerTier));
    }

    public static void updateMaxHealth(Player player) {
        if (player == null) {
            return;
        }
        AttributeInstance maxHealthAttribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttribute == null) {
            return;
        }
        float targetMax = getMaxHealth(player);
        if (maxHealthAttribute.getBaseValue() == targetMax) {
            return;
        }
        maxHealthAttribute.setBaseValue(targetMax);
        if (player.getHealth() > targetMax) {
            player.setHealth(targetMax);
        }
    }

    public static void updateMaxFood(Player player) {
        if (player == null) {
            return;
        }
        int maxFood = getMaxFoodLevel(player);
        if (player.getFoodData() instanceof FoodDataOwnerAccess access) {
            access.matamoros$setMaxFood(maxFood);
        }
    }
}
