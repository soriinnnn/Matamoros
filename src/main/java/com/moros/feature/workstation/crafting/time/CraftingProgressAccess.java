package com.moros.feature.workstation.crafting.time;

import com.moros.feature.workstation.crafting.tier.CraftingTier;

public interface CraftingProgressAccess {
    int matamoros$getCraftProgress();
    int matamoros$getTotalCraftTicks();
    boolean matamoros$isCrafting();
    void matamoros$startCrafting();
    void matamoros$stopCrafting();
    void matamoros$tickCrafting();
    boolean matamoros$isRejected();
    CraftingTier matamoros$getCraftingTier();
}
