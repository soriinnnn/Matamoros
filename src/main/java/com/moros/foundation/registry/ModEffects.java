package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.feature.equipment.effect.CorrosionEffect;
import com.moros.feature.player.nutrition.effect.DiabetesEffect;
import com.moros.feature.player.nutrition.effect.MalnutritionEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
    private ModEffects() {}

    public static final Holder<MobEffect> MALNUTRITION = register("malnutrition", new MalnutritionEffect());
    public static final Holder<MobEffect> DIABETES = register("diabetes", new DiabetesEffect());
    public static final Holder<MobEffect> CORROSION = register("corrosion", new CorrosionEffect());

    public static void initialize() {
        Matamoros.LOGGER.info("Registered mob effects");
    }

    private static Holder<MobEffect> register(String name, MobEffect effect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Matamoros.id(name), effect);
    }
}
