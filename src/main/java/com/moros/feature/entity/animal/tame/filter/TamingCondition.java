package com.moros.feature.entity.animal.tame.filter;

import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface TamingCondition {
    boolean test(Animal animal, Player player, ItemStack food);
}
