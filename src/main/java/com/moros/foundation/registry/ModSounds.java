package com.moros.foundation.registry;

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
    public static final SoundEvent SHADOW_AMBIENT = register("entity.shadow.ambient");
    public static final SoundEvent SHADOW_HURT = register("entity.shadow.hurt");
    public static final SoundEvent SHADOW_DEATH = register("entity.shadow.death");
    public static final SoundEvent WIGHT_AMBIENT = register("entity.wight.ambient");
    public static final SoundEvent WIGHT_HURT = register("entity.wight.hurt");
    public static final SoundEvent WIGHT_DEATH = register("entity.wight.death");
    public static final SoundEvent INVISIBLE_STALKER_AMBIENT = register("entity.invisible_stalker.ambient");
    public static final SoundEvent INVISIBLE_STALKER_HURT = register("entity.invisible_stalker.hurt");
    public static final SoundEvent INVISIBLE_STALKER_DEATH = register("entity.invisible_stalker.death");

    private static SoundEvent register(String name) {
        ResourceLocation id = Matamoros.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {
        Matamoros.LOGGER.info("Registered sounds");
    }
}
