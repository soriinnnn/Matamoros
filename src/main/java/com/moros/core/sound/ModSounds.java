package com.moros.core.sound;

import com.moros.Matamoros;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    private ModSounds() {}

    public static final SoundEvent GHOUL_AMBIENT = register("entity.ghoul.ambient");
    public static final SoundEvent GHOUL_HURT = register("entity.ghoul.hurt");
    public static final SoundEvent GHOUL_DEATH = register("entity.ghoul.death");

    private static SoundEvent register(String name) {
        ResourceLocation id = Matamoros.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {
        Matamoros.LOGGER.info("Registered sounds");
    }
}
