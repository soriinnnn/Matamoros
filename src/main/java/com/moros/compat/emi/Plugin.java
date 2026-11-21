package com.moros.compat.emi;

import com.moros.foundation.registry.ModBlocks;
import com.moros.feature.equipment.item.filter.ModItemFilter;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiInitRegistry;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;

@EmiEntrypoint
public class Plugin implements EmiPlugin {
    @Override
    public void initialize(EmiInitRegistry registry) {
        registry.disableStacks(stack -> ModItemFilter.isDisabled(stack.getItemStack()));
    }

    @Override
    public void register(EmiRegistry registry) {
        registry.removeEmiStacks(stack -> ModItemFilter.isDisabled(stack.getItemStack()));
        registry.removeRecipes(this::shouldRemoveRecipe);
        EmiLeatherRepairRecipe.register(registry);

        registry.addWorkstation(VanillaEmiRecipeCategories.ANVIL_REPAIRING, EmiStack.of(ModBlocks.MITHRIL_ANVIL));
        registry.addWorkstation(VanillaEmiRecipeCategories.ANVIL_REPAIRING, EmiStack.of(ModBlocks.CHIPPED_MITHRIL_ANVIL));
        registry.addWorkstation(VanillaEmiRecipeCategories.ANVIL_REPAIRING, EmiStack.of(ModBlocks.DAMAGED_MITHRIL_ANVIL));
        registry.addWorkstation(VanillaEmiRecipeCategories.ANVIL_REPAIRING, EmiStack.of(ModBlocks.ADAMANTIUM_ANVIL));

        registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, EmiStack.of(ModBlocks.BRICK_FURNACE));
        registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, EmiStack.of(ModBlocks.DEEPSLATE_FURNACE));
        registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, EmiStack.of(ModBlocks.NETHERRACK_FURNACE));
    }

    private boolean shouldRemoveRecipe(EmiRecipe recipe) {
        if (recipe.getCategory() == null) {
            return false;
        }
        String path = recipe.getCategory().getId().getPath();
        if ("ingredient".equals(path) || "info".equals(path)) {
            return false;
        }
        if ("tag".equals(path)) {
            return recipe.getInputs().stream().allMatch(input ->
                !input.getEmiStacks().isEmpty() && input.getEmiStacks().stream().allMatch(s -> ModItemFilter.isDisabled(s.getItemStack()))
            );
        }
        for (EmiStack output : recipe.getOutputs()) {
            if (ModItemFilter.isDisabled(output.getItemStack())) {
                return true;
            }
        }
        for (EmiIngredient input : recipe.getInputs()) {
            if (input.getEmiStacks().isEmpty() || input.getEmiStacks().stream().allMatch(s -> ModItemFilter.isDisabled(s.getItemStack()))) {
                return true;
            }
        }
        return false;
    }
}
