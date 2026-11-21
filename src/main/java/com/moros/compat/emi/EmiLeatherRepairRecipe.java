package com.moros.compat.emi;

import com.moros.Matamoros;
import com.moros.foundation.registry.ModItems;
import com.moros.feature.equipment.recipe.LeatherRepairRecipe;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiPatternCraftingRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.GeneratedSlotWidget;
import dev.emi.emi.api.widget.SlotWidget;
import java.util.List;
import java.util.Random;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class EmiLeatherRepairRecipe extends EmiPatternCraftingRecipe {
    private static final EmiIngredient MATERIAL = EmiIngredient.of(List.of(EmiStack.of(ModItems.LEATHER_CORD), EmiStack.of(Items.STRING)));
    private final Item armor;

    public static void register(EmiRegistry registry) {
        for (Item item : LeatherRepairRecipe.LEATHER_ARMORS) {
            ResourceLocation id = Matamoros.id("/leather_repair_" + BuiltInRegistries.ITEM.getKey(item).getPath());
            registry.addRecipe(new EmiLeatherRepairRecipe(item, id));
        }
    }

    public EmiLeatherRepairRecipe(Item armor, ResourceLocation id) {
        super(List.of(EmiStack.of(armor), MATERIAL), EmiStack.of(armor), id, true);
        this.armor = armor;
    }

    @Override
    public SlotWidget getInputWidget(int slot, int x, int y) {
        return new GeneratedSlotWidget(r -> {
            if (slot == 0) {
                return getArmor(r, false);
            }
            if (slot == 1) {
                return MATERIAL;
            }
            return EmiStack.EMPTY;
        }, unique, x, y);
    }

    @Override
    public SlotWidget getOutputWidget(int x, int y) {
        return new GeneratedSlotWidget(r -> getArmor(r, true), unique, x, y);
    }

    private EmiStack getArmor(Random r, boolean repaired) {
        ItemStack stack = new ItemStack(armor);
        if (stack.getMaxDamage() <= 0) {
            return EmiStack.of(stack);
        }
        int d = r.nextInt(stack.getMaxDamage());
        if (repaired) {
            d -= stack.getMaxDamage() / 4;
            if (d <= 0) {
                return EmiStack.of(new ItemStack(armor));
            }
        }
        stack.setDamageValue(d);
        return EmiStack.of(stack);
    }
}
