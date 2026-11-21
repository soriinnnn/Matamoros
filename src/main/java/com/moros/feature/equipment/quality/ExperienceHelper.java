package com.moros.feature.equipment.quality;

import net.minecraft.world.entity.player.Player;

public final class ExperienceHelper {
    private ExperienceHelper() {}

    public static int getExperienceForLevel(int level) {
        if (level <= 0) {
            return 0;
        }
        if (level <= 16) {
            return level * level + 6 * level;
        }
        if (level <= 31) {
            return (int) (2.5D * level * level - 40.5D * level + 360.0D);
        }
        return (int) (4.5D * level * level - 162.5D * level + 2220.0D);
    }

    public static int getPlayerTotalExperience(Player player) {
        int level = player.experienceLevel;
        int total = getExperienceForLevel(level);
        total += Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
        return total;
    }
}
    