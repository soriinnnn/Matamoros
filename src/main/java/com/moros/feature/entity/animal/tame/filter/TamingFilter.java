package com.moros.feature.entity.animal.tame.filter;

import com.moros.foundation.tag.ModTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TamingFilter {
    private static final List<TamingCondition> CONDITIONS = new ArrayList<>();

    static {
        registerCondition((animal, player, food) -> {
            if (animal instanceof Rabbit rabbit && rabbit.getVariant() == Rabbit.Variant.EVIL) {
                return false;
            }
            if (animal instanceof Llama llama && llama.isTraderLlama()) {
                return false;
            }
            return true;
        });
    }

    private TamingFilter() {}

    public static void registerCondition(TamingCondition condition) {
        CONDITIONS.add(condition);
    }

    public static boolean isTamable(Animal animal) {
        return animal.getType().is(ModTags.EntityTypes.TAMABLE);
    }

    public static boolean canTame(Animal animal, Player player, ItemStack food) {
        if (!isTamable(animal)) {
            return false;
        }
        for (TamingCondition condition : CONDITIONS) {
            if (!condition.test(animal, player, food)) {
                return false;
            }
        }
        return true;
    }
}
