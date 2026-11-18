package com.moros.monster.elemental;

import com.moros.mining.requirement.HarvestLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class ObsidianElemental extends AbstractEarthElemental {
    private static final int XP_REWARD = 100;

    public ObsidianElemental(EntityType<? extends AbstractEarthElemental> entityType, Level level) {
        super(entityType, level, HarvestLevel.IRON, XP_REWARD);
    }
}
