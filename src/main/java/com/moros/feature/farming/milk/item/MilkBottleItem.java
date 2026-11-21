package com.moros.feature.farming.milk.item;

import com.moros.feature.farming.milk.effect.MilkEffectHandler;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class MilkBottleItem extends Item {
    public static final FoodProperties FOOD_PROPERTIES = new FoodProperties.Builder()
            .nutrition(1)
            .saturationModifier(0.3F)
            .alwaysEdible()
            .usingConvertsTo(Items.GLASS_BOTTLE)
            .build();

    public MilkBottleItem(Properties properties) {
        super(properties.food(FOOD_PROPERTIES).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    }

    @Override @NotNull
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (!level.isClientSide()) {
            MilkEffectHandler.removeLastEffect(livingEntity);
        }
        return super.finishUsingItem(stack, level, livingEntity);
    }

    @Override @NotNull
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override @NotNull
    public SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override @NotNull
    public SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }
}
