package com.moros.mixin.recipe;

import com.moros.feature.equipment.item.filter.ModItemFilter;
import java.util.Arrays;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Ingredient.class)
public abstract class IngredientMixin {
    @Shadow
    private ItemStack[] itemStacks;

    @Inject(method = "getItems", at = @At("RETURN"), cancellable = true)
    private void matamoros$getItems(CallbackInfoReturnable<ItemStack[]> cir) {
        ItemStack[] original = cir.getReturnValue();
        if (original == null || original.length == 0) {
            return;
        }
        boolean hasDisabled = false;
        for (ItemStack stack : original) {
            if (ModItemFilter.isDisabled(stack)) {
                hasDisabled = true;
                break;
            }
        }
        if (!hasDisabled) {
            return;
        }
        ItemStack[] filtered = Arrays.stream(original)
            .filter(stack -> !ModItemFilter.isDisabled(stack))
            .toArray(ItemStack[]::new);
        this.itemStacks = filtered;
        cir.setReturnValue(filtered);
    }
}
