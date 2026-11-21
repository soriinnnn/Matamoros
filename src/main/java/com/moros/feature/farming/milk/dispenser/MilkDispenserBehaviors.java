package com.moros.feature.farming.milk.dispenser;

import com.moros.foundation.registry.ModItems;
import net.minecraft.world.level.block.DispenserBlock;

public final class MilkDispenserBehaviors {
    private MilkDispenserBehaviors() {}

    public static void initialize() {
        DispenserBlock.registerProjectileBehavior(ModItems.SPLASH_MILK_BOTTLE);
        DispenserBlock.registerProjectileBehavior(ModItems.LINGERING_MILK_BOTTLE);
        DispenserBlock.registerProjectileBehavior(ModItems.MILK_ARROW);
    }
}
