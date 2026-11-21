package com.moros.feature.workstation.enchanting.menu;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

public class EnchantableSlot extends Slot {
    public EnchantableSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
