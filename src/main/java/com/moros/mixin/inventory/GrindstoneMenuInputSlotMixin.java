package com.moros.mixin.inventory;

import com.moros.foundation.tag.ModTags;
import com.moros.feature.workstation.grindstone.DisenchantingHelper;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = {"net.minecraft.world.inventory.GrindstoneMenu$2", "net.minecraft.world.inventory.GrindstoneMenu$3"})
public abstract class GrindstoneMenuInputSlotMixin {
    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void matamoros$mayPlace(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        if (DisenchantingHelper.isDisenchantableMaterial(itemStack)) {
            cir.setReturnValue(true);
        }
    }
}
