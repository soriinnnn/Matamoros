package com.moros.feature.equipment.reach;

import com.moros.config.EquipmentConfig;
import com.moros.config.ModConfig;
import com.moros.core.registry.ModEnchantments;
import com.moros.core.registry.ModItems;
import com.moros.core.tag.CommonTags;
import com.moros.core.tag.ModTags;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class PlayerReachHandler {
    private PlayerReachHandler() {}

    public static double getEntityInteractionRange(Player player) {
        if (player.isCreative()) {
            return 5.0D;
        }

        EquipmentConfig.Reach config = ModConfig.get().equipment.reach;
        double reach = config.playerBaseEntityReach;
        ItemStack held = player.getMainHandItem();

        if (held.is(ItemTags.SWORDS)) {
            reach += config.swordEntityReachBonus + getEnchantmentLevel(held, ModEnchantments.LUNGE) * config.lungeEntityReachBonus;
        } 
        else if (held.is(CommonTags.Items.DAGGERS)) {
            reach += config.daggerEntityReachBonus;
        } 
        else if (held.is(Items.TRIDENT)) {
            reach += config.tridentEntityReachBonus;
        }
        else if (held.is(Items.MACE)) {
            reach += config.maceEntityReachBonus;
        }
        else if (held.is(ItemTags.PICKAXES) || held.is(ItemTags.AXES) || held.is(ItemTags.SHOVELS) || held.is(ItemTags.HOES) || held.is(CommonTags.Items.HAMMERS)) {
            reach += config.toolsEntityReachBonus;
        }
        else if (held.is(ModTags.Items.STICKS)) {
            reach += config.stickEntityReachBonus;
        }

        if (player.isCrouching() && player.getXRot() > 0.0F) {
            reach += config.sneakLookingDownEntityReachBonus;
        }
        return reach;
    }

    public static double getBlockInteractionRange(Player player) {
        if (player.isCreative()) {
            return 5.0D;
        }
        EquipmentConfig.Reach config = ModConfig.get().equipment.reach;
        double reach = config.playerBaseBlockReach;
        if (player.isCrouching() && player.getXRot() > 0.0F) {
            reach += config.sneakLookingDownBlockReachBonus;
        }
        return reach;
    }

    private static int getEnchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantmentKey) {
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getKey().is(enchantmentKey)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }
}
