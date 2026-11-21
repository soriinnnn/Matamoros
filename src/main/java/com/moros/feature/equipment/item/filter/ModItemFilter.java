package com.moros.feature.equipment.item.filter;

import com.moros.foundation.registry.ModItems;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ModItemFilter {
    private ModItemFilter() {}

    private static final Map<Item, Item> REPLACED_ITEMS;
    private static final Set<Item> REMOVED_ITEMS;
    private static final Set<Item> DISABLED_ITEMS;

    static {
        Map<Item, Item> map = new HashMap<>();

        map.put(Items.WOODEN_SWORD, ModItems.FLINT_KNIFE);
        map.put(Items.WOODEN_SHOVEL, ModItems.FLINT_SHOVEL);
        map.put(Items.WOODEN_AXE, ModItems.FLINT_AXE);

        map.put(Items.STONE_SWORD, ModItems.COPPER_SWORD);
        map.put(Items.STONE_SHOVEL, ModItems.COPPER_SHOVEL);
        map.put(Items.STONE_PICKAXE, ModItems.COPPER_PICKAXE);
        map.put(Items.STONE_AXE, ModItems.COPPER_AXE);
        map.put(Items.STONE_HOE, ModItems.COPPER_HOE);

        map.put(Items.DIAMOND_SWORD, ModItems.MITHRIL_SWORD);
        map.put(Items.DIAMOND_SHOVEL, ModItems.MITHRIL_SHOVEL);
        map.put(Items.DIAMOND_PICKAXE, ModItems.MITHRIL_PICKAXE);
        map.put(Items.DIAMOND_AXE, ModItems.MITHRIL_AXE);
        map.put(Items.DIAMOND_HOE, ModItems.MITHRIL_HOE);
        map.put(Items.DIAMOND_HELMET, ModItems.MITHRIL_HELMET);
        map.put(Items.DIAMOND_CHESTPLATE, ModItems.MITHRIL_CHESTPLATE);
        map.put(Items.DIAMOND_LEGGINGS, ModItems.MITHRIL_LEGGINGS);
        map.put(Items.DIAMOND_BOOTS, ModItems.MITHRIL_BOOTS);
        map.put(Items.DIAMOND_HORSE_ARMOR, ModItems.MITHRIL_HORSE_ARMOR);

        map.put(Items.NETHERITE_SWORD, ModItems.ADAMANTIUM_SWORD);
        map.put(Items.NETHERITE_SHOVEL, ModItems.ADAMANTIUM_SHOVEL);
        map.put(Items.NETHERITE_PICKAXE, ModItems.ADAMANTIUM_PICKAXE);
        map.put(Items.NETHERITE_AXE, ModItems.ADAMANTIUM_AXE);
        map.put(Items.NETHERITE_HOE, ModItems.ADAMANTIUM_HOE);

        map.put(Items.WOLF_ARMOR, ModItems.WOLF_ARMOR);

        REPLACED_ITEMS = Collections.unmodifiableMap(map);

        Set<Item> removed = Set.of(
                Items.WOODEN_PICKAXE,
                Items.WOODEN_HOE
        );
        REMOVED_ITEMS = removed;

        Set<Item> allDisabled = new HashSet<>(map.keySet());
        allDisabled.addAll(removed);
        DISABLED_ITEMS = Collections.unmodifiableSet(allDisabled);
    }

    public static boolean isDisabled(Item item) {
        return DISABLED_ITEMS.contains(item);
    }

    public static boolean isDisabled(ItemStack stack) {
        return stack != null && !stack.isEmpty() && isDisabled(stack.getItem());
    }

    public static ItemStack replace(ItemStack original) {
        if (original == null || original.isEmpty()) {
            return original;
        }
        Item item = original.getItem();
        if (REMOVED_ITEMS.contains(item)) {
            return ItemStack.EMPTY;
        }
        Item replacement = REPLACED_ITEMS.get(item);
        if (replacement == null) {
            return original;
        }
        ItemStack newStack = original.transmuteCopy(replacement, original.getCount());
        if (newStack.isDamageableItem() && original.isDamageableItem() && original.isDamaged()) {
            float damageFraction = (float) original.getDamageValue() / (float) original.getMaxDamage();
            int scaledDamage = Math.round(damageFraction * newStack.getMaxDamage());
            newStack.setDamageValue(Math.clamp(scaledDamage, 1, newStack.getMaxDamage() - 1));
        }
        return newStack;
    }
}
