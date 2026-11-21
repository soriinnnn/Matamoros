package com.moros.mixin.recipe;

import com.moros.feature.equipment.item.filter.ModItemFilter;
import com.moros.feature.equipment.quality.ItemQuality;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SmithingTransformRecipe.class)
public abstract class SmithingTransformRecipeMixin {
    @Shadow @Final
    ItemStack result;

    @Inject(method = "matches(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/world/level/Level;)Z", at = @At("HEAD"), cancellable = true)
    private void matamoros$matches(SmithingRecipeInput input, Level level, CallbackInfoReturnable<Boolean> cir) {
        if (ModItemFilter.isDisabled(input.base()) || ModItemFilter.isDisabled(input.addition()) || ModItemFilter.isDisabled(this.result)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private void matamoros$assemble$validate(SmithingRecipeInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> cir) {
        if (ModItemFilter.isDisabled(input.base()) || ModItemFilter.isDisabled(this.result)) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void matamoros$assemble$quality(SmithingRecipeInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (!result.isEmpty() && ItemQuality.isQualifiable(result)) {
            ItemQuality quality = ItemQuality.getQuality(input.base());
            ItemQuality.applyQuality(result, quality);
        }
    }
}
