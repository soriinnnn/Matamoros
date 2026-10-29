package com.moros.core.registry.particle;

import com.moros.Matamoros;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModParticles {
    private ModParticles() {}

    public static final SimpleParticleType MILK_SPLASH = register("milk_splash", FabricParticleTypes.simple());
    public static final SimpleParticleType MILK_EFFECT = register("milk_effect", FabricParticleTypes.simple());

    public static void initialize() {
        Matamoros.LOGGER.info("Registered particles");
    }

    private static SimpleParticleType register(String name, SimpleParticleType particleType) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, Matamoros.id(name), particleType);
    }
}
