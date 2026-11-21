package com.moros.foundation.registry;

import com.moros.Matamoros;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;

public final class ModPotions {
    private ModPotions() {}

    public static final Holder<Potion> CORROSION = register(
        "corrosion",
        new Potion("corrosion", new MobEffectInstance(ModEffects.CORROSION, 1000, 0))
    );

    public static final Holder<Potion> LONG_CORROSION = register(
        "long_corrosion",
        new Potion("long_corrosion", new MobEffectInstance(ModEffects.CORROSION, 2000, 0))
    );

    public static final Holder<Potion> STRONG_CORROSION = register("strong_corrosion",
        new Potion("strong_corrosion", new MobEffectInstance(ModEffects.CORROSION, 500, 1))
    );

    public static void initialize() {
        Matamoros.LOGGER.info("Registered potions");
    }

    private static Holder<Potion> register(String name, Potion potion) {
        return Registry.registerForHolder(BuiltInRegistries.POTION, Matamoros.id(name), potion);
    }
}
