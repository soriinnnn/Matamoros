package com.moros.furnace;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

public final class FurnaceHandler {
    private static final int INPUT_SLOT = 0;
    private static final int OUTPUT_SLOT = 2;
    private static final int FUEL_SLOT = 1;

    private FurnaceHandler() {}

    public static boolean canBurn(RegistryAccess registryAccess, @Nullable RecipeHolder<?> recipeHolder, NonNullList<ItemStack> slots, int maxStackSize) {
        if (recipeHolder == null || slots.get(INPUT_SLOT).isEmpty()) {
            return false;
        }

        ItemStack result = recipeHolder.value().getResultItem(registryAccess);
        if (result.isEmpty()) {
            return false;
        }
        ItemStack output = slots.get(OUTPUT_SLOT);
        if (output.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(output, result)) {
            return false;
        }

        int resultCount = result.getCount();
        int max = Math.min(maxStackSize, Math.min(output.getMaxStackSize(), result.getMaxStackSize()));
        return output.getCount() + resultCount <= max;
    }

    public static boolean burn(RegistryAccess registryAccess, @Nullable RecipeHolder<?> recipeHolder, NonNullList<ItemStack> slots, int maxStackSize) {
        if (recipeHolder == null) {
            return false;
        }

        ItemStack input = slots.get(INPUT_SLOT);
        ItemStack output = slots.get(OUTPUT_SLOT);
        ItemStack result = recipeHolder.value().getResultItem(registryAccess);
        int resultCount = result.getCount();

        if (output.isEmpty()) {
            slots.set(OUTPUT_SLOT, result.copy());
        } 
        else if (ItemStack.isSameItemSameComponents(output, result)) {
            output.grow(resultCount);
        }
        if (input.is(Blocks.WET_SPONGE.asItem()) && !slots.get(FUEL_SLOT).isEmpty() && slots.get(FUEL_SLOT).is(Items.BUCKET)) {
            slots.set(FUEL_SLOT, new ItemStack(Items.WATER_BUCKET));
        }

        input.shrink(1);
        return true;
    }
}
