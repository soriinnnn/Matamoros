package com.moros.client.particle;

import com.moros.core.registry.ModParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.particle.SplashParticle;

public final class ModParticleProviders {
    private ModParticleProviders() {}

    public static void initialize() {
        ParticleFactoryRegistry.getInstance().register(ModParticles.MILK_SPLASH, SplashParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.MILK_EFFECT, SpellParticle.Provider::new);
    }
}
