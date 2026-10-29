package com.moros.core.recipe;

import com.moros.core.registry.item.ModItems;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModBrewingRecipes {
    private ModBrewingRecipes() {}

    public static void initialize() {
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
            builder.registerItemRecipe(ModItems.MILK_BOTTLE, Ingredient.of(Items.GUNPOWDER), ModItems.SPLASH_MILK_BOTTLE);
            builder.registerItemRecipe(ModItems.SPLASH_MILK_BOTTLE, Ingredient.of(Items.DRAGON_BREATH), ModItems.LINGERING_MILK_BOTTLE);
        });
    }
}
