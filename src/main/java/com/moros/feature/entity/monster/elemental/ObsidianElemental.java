package com.moros.feature.entity.monster.elemental;

import com.moros.feature.equipment.tool.requirement.HarvestLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class ObsidianElemental extends AbstractEarthElemental {
    private static final int XP_REWARD = 100;

    public ObsidianElemental(EntityType<? extends AbstractEarthElemental> entityType, Level level) {
        super(entityType, level, HarvestLevel.IRON, XP_REWARD);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createElementalAttributes(20.0, 8.0, 0.8);
    }
}
