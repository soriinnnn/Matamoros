package com.moros.mixin.block;

import com.moros.furnace.FurnaceHandler;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    @Inject(method = "canBurn", at = @At("HEAD"), cancellable = true)
    private static void matamoros$canBurn(RegistryAccess registryAccess, @Nullable RecipeHolder<?> recipeHolder, NonNullList<ItemStack> slots, int maxStackSize, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(FurnaceHandler.canBurn(registryAccess, recipeHolder, slots, maxStackSize));
    }

    @Inject(method = "burn", at = @At("HEAD"), cancellable = true)
    private static void matamoros$burn(RegistryAccess registryAccess, @Nullable RecipeHolder<?> recipeHolder, NonNullList<ItemStack> slots, int maxStackSize, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(FurnaceHandler.burn(registryAccess, recipeHolder, slots, maxStackSize));
    }
}
