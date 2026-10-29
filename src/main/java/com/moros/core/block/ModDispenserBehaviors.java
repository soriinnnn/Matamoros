package com.moros.core.block;

import com.moros.core.registry.item.ModItems;
import net.minecraft.world.level.block.DispenserBlock;

public final class ModDispenserBehaviors {
    private ModDispenserBehaviors() {}

    public static void initialize() {
        DispenserBlock.registerProjectileBehavior(ModItems.SPLASH_MILK_BOTTLE);
        DispenserBlock.registerProjectileBehavior(ModItems.LINGERING_MILK_BOTTLE);
        DispenserBlock.registerProjectileBehavior(ModItems.MILK_ARROW);
    }
}
