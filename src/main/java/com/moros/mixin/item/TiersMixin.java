package com.moros.mixin.item;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Tiers.class)
public abstract class TiersMixin {
    @Inject(method = "getRepairIngredient", at = @At("HEAD"), cancellable = true)
    private void matamoros$getRepairIngredient(CallbackInfoReturnable<Ingredient> cir) {
        if ((Object) this == Tiers.IRON) {
            cir.setReturnValue(Ingredient.of(Items.IRON_NUGGET));
        } 
        else if ((Object) this == Tiers.GOLD) {
            cir.setReturnValue(Ingredient.of(Items.GOLD_NUGGET));
        }
    }
}
