package com.moros.mixin.block;

import com.moros.foundation.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingStandBlockEntityMixin {
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void matamoros$canPlaceItem(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot >= 0 && slot <= 2 && (stack.is(ModItems.MILK_BOTTLE) || stack.is(ModItems.SPLASH_MILK_BOTTLE) || stack.is(ModItems.LINGERING_MILK_BOTTLE))) {
            cir.setReturnValue(true);
        }
    }
}
