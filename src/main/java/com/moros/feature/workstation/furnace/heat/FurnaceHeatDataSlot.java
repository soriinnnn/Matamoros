package com.moros.feature.workstation.furnace.heat;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.DataSlot;

public class FurnaceHeatDataSlot extends DataSlot {
    private final Container container;
    private int value = FurnaceHeatManager.NO_HEAT;

    public FurnaceHeatDataSlot(Container container) {
        this.container = container;
    }

    @Override
    public int get() {
        return container instanceof FurnaceHeatAccess access ? access.matamoros$getActiveFuelHeatLevel() : value;
    }

    @Override
    public void set(int value) {
        this.value = value;
    }
}
