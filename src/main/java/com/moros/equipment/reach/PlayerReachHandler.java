package com.moros.equipment.reach;

import com.moros.config.EquipmentConfig;
import com.moros.config.ModConfig;
import com.moros.core.registry.item.ModItems;
import com.moros.equipment.item.DaggerItem;
import com.moros.equipment.item.HammerItem;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PlayerReachHandler {
    private PlayerReachHandler() {}

    public static double getEntityInteractionRange(Player player) {
        if (player.isCreative()) {
            return 5.0D;
        }

        EquipmentConfig.ReachConfig config = ModConfig.get().equipment.reach;
        double reach = config.playerBaseEntityReach;
        ItemStack held = player.getMainHandItem();

        if (held.is(ItemTags.SWORDS)) {
            reach += config.swordEntityReachBonus;
        } 
        else if (held.getItem() instanceof DaggerItem) {
            reach += config.daggerEntityReachBonus;
        } 
        else if (held.is(Items.TRIDENT)) {
            reach += config.tridentEntityReachBonus;
        } 
        else if (held.is(ItemTags.PICKAXES) || held.is(ItemTags.AXES) || held.is(ItemTags.SHOVELS) || held.is(ItemTags.HOES) || held.getItem() instanceof HammerItem || held.is(Items.MACE) || held.is(ModItems.FLINT_HATCHET)) {
            reach += config.toolsEntityReachBonus;
        } 
        else if (held.is(Items.STICK) || held.is(Items.BONE)) {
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
        EquipmentConfig.ReachConfig config = ModConfig.get().equipment.reach;
        double reach = config.playerBaseBlockReach;
        if (player.isCrouching() && player.getXRot() > 0.0F) {
            reach += config.sneakLookingDownBlockReachBonus;
        }
        return reach;
    }
}
