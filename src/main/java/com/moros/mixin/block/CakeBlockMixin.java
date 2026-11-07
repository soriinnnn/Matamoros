package com.moros.mixin.block;

import com.moros.core.item.CustomItemFood;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.block.CakeBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CakeBlock.class)
public abstract class CakeBlockMixin {
    @Redirect(method = "eat", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;eat(IF)V"))
    private static void matamoros$eatCakeSlice(FoodData foodData, int nutrition, float saturationModifier) {
        foodData.eat(CustomItemFood.CAKE_SLICE_NUTRITION, CustomItemFood.CAKE_SLICE_SATURATION);
    }
}
