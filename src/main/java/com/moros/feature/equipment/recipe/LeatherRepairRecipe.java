package com.moros.feature.equipment.recipe;

import com.moros.foundation.registry.ModRecipes;
import com.moros.foundation.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class LeatherRepairRecipe extends CustomRecipe {
    public static final Item[] LEATHER_ARMORS = new Item[]{Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS};

    public LeatherRepairRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean isLeatherArmor(ItemStack stack) {
        for (Item item : LEATHER_ARMORS) {
            if (stack.is(item)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack leatherPiece = ItemStack.EMPTY;
        int cordCount = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (isLeatherArmor(stack)) {
                if (!leatherPiece.isEmpty()) {
                    return false;
                }
                if (!stack.isDamaged()) {
                    return false;
                }
                leatherPiece = stack;
            } 
            else if (stack.is(ModItems.LEATHER_CORD) || stack.is(Items.STRING)) {
                cordCount++;
            } 
            else {
                return false;
            }
        }
        if (leatherPiece.isEmpty() || cordCount < 1 || cordCount > 4) {
            return false;
        }
        int quarter = (int) Math.ceil(leatherPiece.getMaxDamage() / 4.0);
        if ((cordCount - 1) * quarter >= leatherPiece.getDamageValue()) {
            return false;
        }
        return true;
    }

    @Override @NotNull
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack leatherPiece = ItemStack.EMPTY;
        int cordCount = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (isLeatherArmor(stack)) {
                leatherPiece = stack;
            } 
            else if (stack.is(ModItems.LEATHER_CORD) || stack.is(Items.STRING)) {
                cordCount++;
            }
        }
        if (!leatherPiece.isEmpty()) {
            ItemStack result = leatherPiece.copy();
            int quarter = (int) Math.ceil(result.getMaxDamage() / 4.0);
            result.setDamageValue(Math.max(0, result.getDamageValue() - (quarter * cordCount)));
            return result;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override @NotNull
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.LEATHER_REPAIR_SERIALIZER;
    }
}
