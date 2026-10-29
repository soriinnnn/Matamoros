package com.moros.core.item.trait;

import com.moros.core.registry.item.ModItems;
import com.moros.core.registry.material.ModArmorMaterials;
import com.moros.core.util.ModColors;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

public final class MithrilTraits {
    private MithrilTraits() {}

    public static boolean isWearingMithrilChestplate(Player player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.MITHRIL_CHESTPLATE);
    }

    public static boolean canAccelerateRegen(Player player, int foodLevel) {
        return foodLevel >= 18 && isWearingMithrilChestplate(player);
    }

    public static void appendArmorHoverText(ItemStack stack, Holder<ArmorMaterial> material, ArmorItem.Type type, List<Component> tooltipComponents) {
        if (!material.equals(ModArmorMaterials.MITHRIL)) {
            return;
        }
        if (type == ArmorItem.Type.CHESTPLATE) {
            tooltipComponents.add(Component.translatable("item.matamoros.mithril_chestplate.tooltip").withColor(ModColors.AQUAMARINE));
        }
    }
}
