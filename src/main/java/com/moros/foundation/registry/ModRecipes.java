package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.feature.equipment.recipe.LeatherRepairRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public final class ModRecipes {
    private ModRecipes() {}

    public static final RecipeSerializer<LeatherRepairRecipe> LEATHER_REPAIR_SERIALIZER = 
        Registry.register(
            BuiltInRegistries.RECIPE_SERIALIZER, 
            Matamoros.id("crafting_leather_repair"), 
            new SimpleCraftingRecipeSerializer<>(LeatherRepairRecipe::new)
        );

    public static void initialize() {}
}
