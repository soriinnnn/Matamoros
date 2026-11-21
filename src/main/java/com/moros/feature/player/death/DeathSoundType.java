package com.moros.feature.player.death;

import com.moros.config.ModConfig;

public enum DeathSoundType {
    ENDER_DRAGON,
    ENDER_DRAGON_EMPOWERED,
    ENDER_MAN;

    public static DeathSoundType fromDeaths(int deaths) {
        if (deaths == ModConfig.get().player.death.endermanAggroThresholdDeaths) {
            return ENDER_MAN;
        }
        if (deaths <= ModConfig.get().player.death.dragonHealthScalingStartDeaths) {
            return ENDER_DRAGON;
        }
        return ENDER_DRAGON_EMPOWERED;
    }
}
