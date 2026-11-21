package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.feature.workstation.enchanting.menu.TieredEnchantmentMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    private ModMenus() {}

    public static final MenuType<TieredEnchantmentMenu> TIERED_ENCHANTMENT = Registry.register(
        BuiltInRegistries.MENU,
        Matamoros.id("tiered_enchantment"),
        new MenuType<>(TieredEnchantmentMenu::new, FeatureFlags.VANILLA_SET)
    );

    public static void initialize() {
        Matamoros.LOGGER.info("Registered menus");
    }
}
