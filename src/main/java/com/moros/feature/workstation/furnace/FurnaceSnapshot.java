package com.moros.feature.workstation.furnace;

import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

public record FurnaceSnapshot(boolean lit, int litTime, int cookProgress, int inputCount, int fuelCount) {
    static FurnaceSnapshot of(AbstractFurnaceBlockEntity furnace, FurnaceCatchUpAccess access) {
        return new FurnaceSnapshot(
            access.matamoros$isLit(), 
            access.matamoros$getLitTime(), 
            access.matamoros$getCookingProgress(), 
            furnace.getItem(FurnaceHandler.INPUT_SLOT).getCount(), 
            furnace.getItem(FurnaceHandler.FUEL_SLOT).getCount()
        );
    }
}
