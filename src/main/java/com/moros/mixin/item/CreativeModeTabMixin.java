package com.moros.mixin.item;

import com.moros.feature.equipment.item.filter.ModItemFilter;
import java.util.Collection;
import java.util.Set;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeTab.class)
public abstract class CreativeModeTabMixin {
    @Shadow
    private Collection<ItemStack> displayItems;

    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    @Inject(method = "buildContents", at = @At("RETURN"))
    private void matamoros$buildContents(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        if (this.displayItems != null) {
            this.displayItems.removeIf(ModItemFilter::isDisabled);
        }
        if (this.displayItemsSearchTab != null) {
            this.displayItemsSearchTab.removeIf(ModItemFilter::isDisabled);
        }
    }
}
