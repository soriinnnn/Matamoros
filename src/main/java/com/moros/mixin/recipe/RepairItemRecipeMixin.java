package com.moros.mixin.recipe;

import com.moros.feature.equipment.item.filter.ModItemFilter;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RepairItemRecipe.class)
public abstract class RepairItemRecipeMixin {
    @Inject(method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z", at = @At("HEAD"), cancellable = true)
    private void matamoros$matches(CraftingInput input, Level level, CallbackInfoReturnable<Boolean> cir) {
        for (ItemStack stack : input.items()) {
            if (ModItemFilter.isDisabled(stack)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private void matamoros$assemble(CraftingInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> cir) {
        for (ItemStack stack : input.items()) {
            if (ModItemFilter.isDisabled(stack)) {
                cir.setReturnValue(ItemStack.EMPTY);
                return;
            }
        }
    }
}
