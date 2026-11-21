package com.moros.client.feature.screen;

import com.moros.core.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;

public final class ModScreens {
    private ModScreens() {}

    public static void initialize() {
        MenuScreens.register(ModMenus.TIERED_ENCHANTMENT, TieredEnchantmentScreen::new);
    }
}
