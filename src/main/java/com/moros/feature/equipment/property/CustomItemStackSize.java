package com.moros.feature.equipment.property;

import com.moros.Matamoros;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class CustomItemStackSize {
    private static final int STEW_MAX_STACK_SIZE = 16;

    private CustomItemStackSize() {}

    public static void initialize() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            applyStackSize(context, Items.BEETROOT_SOUP, STEW_MAX_STACK_SIZE);
            applyStackSize(context, Items.MUSHROOM_STEW, STEW_MAX_STACK_SIZE);
            applyStackSize(context, Items.RABBIT_STEW, STEW_MAX_STACK_SIZE);
            applyStackSize(context, Items.SUSPICIOUS_STEW, STEW_MAX_STACK_SIZE);
        });
        Matamoros.LOGGER.info("Registered item stack size modifications");
    }

    private static void applyStackSize(DefaultItemComponentEvents.ModifyContext context, Item item, int stackSize) {
        context.modify(item, builder -> builder.set(DataComponents.MAX_STACK_SIZE, stackSize));
    }
}
