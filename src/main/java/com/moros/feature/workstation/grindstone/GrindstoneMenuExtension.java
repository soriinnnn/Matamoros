package com.moros.feature.workstation.grindstone;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface GrindstoneMenuExtension {
    int matamoros$getXpReward();
    void matamoros$onTakeMaterial(Player player, ItemStack resultStack);
}
