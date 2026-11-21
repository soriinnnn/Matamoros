package com.moros.mixin.recipe;

import com.moros.foundation.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionBrewing.class)
public abstract class PotionBrewingMixin {
    @Inject(method = "isContainer", at = @At("HEAD"), cancellable = true)
    private void matamoros$isContainer(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(ModItems.MILK_BOTTLE) || stack.is(ModItems.SPLASH_MILK_BOTTLE)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private void matamoros$mix(ItemStack ingredient, ItemStack container, CallbackInfoReturnable<ItemStack> cir) {
        if (container.is(ModItems.MILK_BOTTLE) && ingredient.is(Items.GUNPOWDER)) {
            cir.setReturnValue(container.transmuteCopy(ModItems.SPLASH_MILK_BOTTLE));
            return;
        }
        if (container.is(ModItems.SPLASH_MILK_BOTTLE) && ingredient.is(Items.DRAGON_BREATH)) {
            cir.setReturnValue(container.transmuteCopy(ModItems.LINGERING_MILK_BOTTLE));
        }
    }
}
