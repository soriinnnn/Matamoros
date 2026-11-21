package com.moros.mixin.entity.villager;

import com.moros.feature.equipment.item.filter.ModItemFilter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MerchantOffer.class)
public abstract class MerchantOfferMixin {
    @ModifyVariable(method = "<init>(Lnet/minecraft/world/item/trading/ItemCost;Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;IIIFI)V", at = @At("HEAD"), argsOnly = true)
    private static ItemStack matamoros$init(ItemStack result) {
        return ModItemFilter.replace(result);
    }
}
