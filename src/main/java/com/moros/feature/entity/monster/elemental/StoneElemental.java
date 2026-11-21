package com.moros.feature.entity.monster.elemental;

import com.moros.feature.equipment.tool.requirement.HarvestLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

public class StoneElemental extends AbstractEarthElemental {
    private static final int XP_REWARD = 50;

    public StoneElemental(EntityType<? extends AbstractEarthElemental> entityType, Level level) {
        super(entityType, level, HarvestLevel.COPPER, XP_REWARD);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createElementalAttributes(12.0, 4.0, 0.6);
    }
}
