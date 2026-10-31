package com.moros.mixin.inventory;

import com.moros.equipment.item.filter.ModItemFilter;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {
    @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
    private void matamoros$computeResult(ItemStack itemStack, ItemStack itemStack2, CallbackInfoReturnable<ItemStack> cir) {
        if (ModItemFilter.isDisabled(itemStack) || ModItemFilter.isDisabled(itemStack2)) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
