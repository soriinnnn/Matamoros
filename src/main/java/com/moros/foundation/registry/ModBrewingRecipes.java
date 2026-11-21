package com.moros.foundation.registry;

import com.moros.foundation.registry.ModPotions;
import com.moros.foundation.registry.ModItems;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModBrewingRecipes {
    private ModBrewingRecipes() {}

    public static void initialize() {
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
            builder.registerItemRecipe(ModItems.MILK_BOTTLE, Ingredient.of(Items.GUNPOWDER), ModItems.SPLASH_MILK_BOTTLE);
            builder.registerItemRecipe(ModItems.SPLASH_MILK_BOTTLE, Ingredient.of(Items.DRAGON_BREATH), ModItems.LINGERING_MILK_BOTTLE);
            builder.addMix(Potions.AWKWARD, ModItems.BLACK_SLIME_BALL, ModPotions.CORROSION);
            builder.addMix(ModPotions.CORROSION, Items.REDSTONE, ModPotions.LONG_CORROSION);
            builder.addMix(ModPotions.CORROSION, Items.GLOWSTONE_DUST, ModPotions.STRONG_CORROSION);
        });
    }
}
