package com.moros.mixin.item;

import com.moros.feature.equipment.property.CustomItemFood;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MilkBucketItem.class)
public abstract class MilkBucketItemMixin {
    @Inject(method = "finishUsingItem", at = @At("HEAD"))
    private void matamoros$finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity, CallbackInfoReturnable<ItemStack> cir) {
        if (!level.isClientSide() && livingEntity instanceof Player player) {
            player.getFoodData().eat(CustomItemFood.MILK_BUCKET_NUTRITION, CustomItemFood.MILK_BUCKET_SATURATION);
        }
    }
}
