package com.moros.feature.equipment.quality;

import com.moros.foundation.registry.ModDataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public final class QualityGenerator {
    private QualityGenerator() {}

    public static ItemQuality rollQuality(RandomSource random) {
        float roll = random.nextFloat();
        if (roll < 0.01F) {
            return ItemQuality.MASTERWORK;
        }
        if (roll < 0.05F) {
            return ItemQuality.EXCEPTIONAL;
        }
        if (roll < 0.10F) {
            return ItemQuality.SUPERIOR;
        }
        if (roll < 0.25F) {
            return ItemQuality.FINE;
        }
        return ItemQuality.NORMAL;
    }

    public static void applyRandomQualityIfQualifiable(ItemStack stack, RandomSource random) {
        if (stack.isEmpty() || !ItemQuality.isQualifiable(stack) || stack.has(ModDataComponents.QUALITY)) {
            return;
        }
        ItemQuality.applyQuality(stack, rollQuality(random));
    }
}
