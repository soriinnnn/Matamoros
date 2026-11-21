package com.moros.feature.equipment.trait;

import com.moros.config.ModConfig;
import com.moros.foundation.util.ModColors;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;

public final class LeatherTraits {
    private LeatherTraits() {}

    public static int getWornLeatherPieces(Player player) {
        if (player == null) {
            return 0;
        }
        int count = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (!slot.isArmor()) {
                continue;
            }
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof ArmorItem armorItem && armorItem.getMaterial().equals(ArmorMaterials.LEATHER)) {
                count++;
            }
        }
        return count;
    }

    public static boolean hasAnimalStealth(Player player) {
        if (player == null) {
            return false;
        }
        return getWornLeatherPieces(player) >= ModConfig.get().traits.leather.requiredPieces;
    }

    public static void appendArmorHoverText(ItemStack stack, Holder<ArmorMaterial> material, List<Component> tooltipComponents) {
        if (!material.equals(ArmorMaterials.LEATHER) || stack.getItem() instanceof AnimalArmorItem) {
            return;
        }
        int index = Math.min(1, tooltipComponents.size());
        tooltipComponents.add(index, Component.translatable("item.matamoros.leather_armor.tooltip").withColor(ModColors.TERRACOTTA));
    }
}
