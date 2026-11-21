package com.moros.feature.equipment.property;
import com.moros.foundation.registry.ModItems;

import com.moros.Matamoros;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class CustomItemFood {
    private CustomItemFood() {}

    public static int MILK_BUCKET_NUTRITION = 4;
    public static float MILK_BUCKET_SATURATION = 0.2F;
    public static int CAKE_SLICE_NUTRITION = 2;
    public static float CAKE_SLICE_SATURATION = 0.4F;

    public static void initialize() {
        DefaultItemComponentEvents.MODIFY.register(CustomItemFood::setItemsFood);
        Matamoros.LOGGER.info("Registered custom food modifications");
    }

    private static void setItemsFood(DefaultItemComponentEvents.ModifyContext context) {
        setFood(context, Items.GLOW_BERRIES, 1, 0.2F);
        setFood(context, Items.SWEET_BERRIES, 1, 0.2F);
        setFood(context, ModItems.BLUE_BERRY, 1, 0.2F);
        
        setFood(context, Items.HONEY_BOTTLE, 4, 0.2F);
        setFood(context, ModItems.MILK_BOWL, 1, 0.2F);
        setFood(context, ModItems.MILK_BOTTLE, 1, 0.2F);
        
        setFood(context, Items.MELON_SLICE, 2, 0.4F);
        setFood(context, ModItems.PUMPKIN_SLICE, 3, 0.4F);
        setFood(context, Items.APPLE, 3, 0.4F);
        setFood(context, Items.CHORUS_FRUIT, 3, 0.4F);

        setFood(context, Items.GOLDEN_CARROT, 4, 1.2F);
        setFood(context, Items.GOLDEN_APPLE, 4, 1.2F);
        setFood(context, Items.ENCHANTED_GOLDEN_APPLE, 6, 1.2F);

        setFood(context, Items.POTATO, 2, 0.4F);
        setFood(context, Items.CARROT, 2, 0.4F);
        setFood(context, Items.BEETROOT, 2, 0.4F);
        setFood(context, ModItems.ONION, 2, 0.4F);
        setFood(context, ModItems.TOMATO, 2, 0.4F);
        setFood(context, ModItems.CABBAGE, 2, 0.5F);
        setFood(context, ModItems.CABBAGE_LEAF, 1, 0.1F);

        setFood(context, Items.DRIED_KELP, 1, 0.2F);
        setFood(context, Items.BAKED_POTATO, 4, 0.6F);

        setFood(context, Items.BEEF, 3, 0.4F);
        setFood(context, Items.PORKCHOP, 3, 0.4F);
        setFood(context, Items.MUTTON, 3, 0.4F);
        setFood(context, Items.CHICKEN, 3, 0.4F);
        setFood(context, Items.RABBIT, 3, 0.4F);

        setFood(context, Items.COOKED_BEEF, 6, 0.8F);
        setFood(context, Items.COOKED_PORKCHOP, 6, 0.8F);
        setFood(context, Items.COOKED_MUTTON, 6, 0.8F);
        setFood(context, Items.COOKED_CHICKEN, 6, 0.8F);
        setFood(context, Items.COOKED_RABBIT, 6, 0.8F);
        
        setFood(context, Items.COD, 2, 0.2F);
        setFood(context, Items.SALMON, 2, 0.2F);
        setFood(context, Items.TROPICAL_FISH, 2, 0.2F);
        setFood(context, Items.PUFFERFISH, 2, 0.2F);

        setFood(context, Items.COOKED_COD, 4, 0.8F);
        setFood(context, Items.COOKED_SALMON, 4, 0.8F);

        setFood(context, Items.BREAD, 3, 0.8F);
        setFood(context, ModItems.CHEESE, 4, 0.6F);
        setFood(context, ModItems.BARBECUE_STICK, 8, 0.8F);
        setFood(context, ModItems.FRIED_EGG, 4, 0.5F);
        setFood(context, ModItems.EGG_SANDWICH, 10, 0.8F);
        setFood(context, ModItems.CHICKEN_SANDWICH, 10, 0.8F);
        setFood(context, ModItems.HAMBURGER, 11, 0.8F);
        setFood(context, ModItems.BACON_SANDWICH, 10, 0.8F);
        setFood(context, ModItems.MUTTON_WRAP, 10, 0.8F);
        setFood(context, ModItems.COOKED_RICE, 4, 0.6F);
        setFood(context, ModItems.FRIED_RICE, 12, 1.0F);
        setFood(context, ModItems.TROPICAL_FISH_ROLL, 7, 0.8F);
        setFood(context, ModItems.KELP_ROLL, 12, 0.8F);
        setFood(context, ModItems.KELP_ROLL_SLICE, 4, 0.8F);

        setFood(context, ModItems.FRUIT_SALAD, 6, 0.6F, new MobEffectInstance(MobEffects.REGENERATION, 200, 0), 1.0F);
        setFood(context, ModItems.MIXED_SALAD, 7, 0.6F);
        setFood(context, ModItems.NETHER_SALAD, 5, 0.6F, new MobEffectInstance(MobEffects.CONFUSION, 300, 0), 1.0F);

        setFood(context, ModItems.CHICKEN_SOUP, 14, 1.0F);
        setFood(context, ModItems.VEGETABLE_SOUP, 14, 1.0F);
        setFood(context, ModItems.FISH_STEW, 14, 1.0F);
        setFood(context, ModItems.PUMPKIN_SOUP, 14, 1.0F);
        setFood(context, Items.RABBIT_STEW, 14, 1.0F);
        setFood(context, Items.BEETROOT_SOUP, 6, 0.6F);
        setFood(context, Items.MUSHROOM_STEW, 6, 0.6F);
        setFood(context, Items.SUSPICIOUS_STEW, 6, 0.6F);

        setFood(context, Items.COOKIE, 2, 0.5F);
        setFood(context, ModItems.HONEY_COOKIE, 2, 0.5F);
        setFood(context, ModItems.SWEET_BERRY_COOKIE, 2, 0.5F);
        setFood(context, ModItems.BLUE_BERRY_COOKIE, 2, 0.5F);
        setFood(context, ModItems.GLOW_BERRY_COOKIE, 2, 0.5F);
        setFood(context, Items.PUMPKIN_PIE, 7, 0.6F, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0), 1.0F);
        setFood(context, ModItems.APPLE_PIE, 7, 0.6F, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0), 1.0F);
        setFood(context, ModItems.CHOCOLATE_PIE, 7, 0.6F, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0), 1.0F);
        setFood(context, ModItems.SWEET_BERRY_CHEESECAKE, 7, 0.6F, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0), 1.0F);
        setFood(context, ModItems.BLUE_BERRY_CHEESECAKE, 7, 0.6F, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0), 1.0F);
        setFood(context, ModItems.GLOW_BERRY_CHEESECAKE, 7, 0.6F, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0), 1.0F);
        setFood(context, ModItems.MELON_POPSICLE, 6, 0.6F, new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 500, 0), 1.0F);
        
        setFood(context, Items.POISONOUS_POTATO, 2, 0.4F);
        setFood(context, Items.ROTTEN_FLESH, 4, 0.1F);
        setFood(context, Items.SPIDER_EYE, 2, 0.8F);
    }

    private static void setFood(DefaultItemComponentEvents.ModifyContext context, Item item, int nutrition, float saturationModifier) {
        context.modify(item, builder -> {
            FoodProperties existing = item.components().get(DataComponents.FOOD);
            if (existing == null) {
                builder.set(DataComponents.FOOD, new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier).build());
                return;
            }
            builder.set(DataComponents.FOOD, new FoodProperties(
                nutrition, 
                nutrition * saturationModifier * 2.0F, 
                existing.canAlwaysEat(), 
                existing.eatSeconds(), 
                existing.usingConvertsTo(), 
                existing.effects()
            ));
        });
    }

    private static void setFood(DefaultItemComponentEvents.ModifyContext context, Item item, int nutrition, float saturationModifier, MobEffectInstance effect, float probability) {
        context.modify(item, builder -> {
            FoodProperties existing = item.components().get(DataComponents.FOOD);
            List<FoodProperties.PossibleEffect> effects = addEffect(existing == null ? new ArrayList<>() : existing.effects(), effect, probability);
            FoodProperties base = existing != null ? existing : new FoodProperties(0, 0, false, 1.6F, Optional.empty(), List.of());
            builder.set(DataComponents.FOOD, new FoodProperties(
                nutrition,
                nutrition * saturationModifier * 2.0F,
                base.canAlwaysEat(), 
                base.eatSeconds(),
                base.usingConvertsTo(),
                effects
            ));
        });
    }
    
    private static List<FoodProperties.PossibleEffect> addEffect(List<FoodProperties.PossibleEffect> currentEffects, MobEffectInstance newEffect, float probability) {
        List<FoodProperties.PossibleEffect> effects = new ArrayList<>();
        for (FoodProperties.PossibleEffect effect : currentEffects) {
            if (effect.effect().getEffect() != newEffect.getEffect()) {
                effects.add(effect);
            }
        }
        effects.add(new FoodProperties.PossibleEffect(newEffect, probability));
        return effects;
    }
}
