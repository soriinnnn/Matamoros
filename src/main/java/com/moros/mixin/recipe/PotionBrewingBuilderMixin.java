package com.moros.mixin.recipe;

import com.moros.foundation.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PotionBrewing.Builder.class)
public abstract class PotionBrewingBuilderMixin {
    @Inject(method = "expectPotion", at = @At("HEAD"), cancellable = true)
    private static void matamoros$expectPotion(Item item, CallbackInfo ci) {
        if (item == ModItems.MILK_BOTTLE || item == ModItems.SPLASH_MILK_BOTTLE || item == ModItems.LINGERING_MILK_BOTTLE) {
            ci.cancel();
        }
    }
}
