package com.moros.feature.equipment.durability;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public final class DurabilityGenerator {
    private DurabilityGenerator() {}

    public static double rollDurabilityRatio(RandomSource random) {
        double roll = random.nextDouble();
        if (roll < 0.10D) {
            return 0.20D + random.nextDouble() * 0.20D;
        }
        if (roll < 0.40D) {
            return 0.30D + random.nextDouble() * 0.30D;
        }
        if (roll < 0.90D) {
            return 0.40D + random.nextDouble() * 0.40D;
        }
        return 0.50D + random.nextDouble() * 0.50D;
    }
    
    public static void applyRandomDurabilityIfDamageable(ItemStack stack, RandomSource random) {
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            return;
        }
        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 1) {
            return;
        }
        double durabilityRatio = rollDurabilityRatio(random);
        int damage = (int) Math.round(maxDamage * (1.0D - durabilityRatio));
        damage = Math.clamp(damage, 1, maxDamage - 1);
        stack.setDamageValue(damage);
    }
}
