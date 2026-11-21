package com.moros.feature.world.dimension.underworld;

import com.moros.config.ModConfig;
import com.moros.feature.world.dimension.ModDimensions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;

public final class UnderworldSpawnHandler {
    private UnderworldSpawnHandler() {}

    public static void onSpawn(Mob mob, ServerLevel level) {
        if (level.dimension() != ModDimensions.UNDERWORLD_LEVEL || !ModConfig.get().world.underworld.overrideMonsterFollowRange || !(mob instanceof Monster monster)) {
            return;
        }
        AttributeInstance attribute = monster.getAttribute(Attributes.FOLLOW_RANGE);
        if (attribute != null) {
            attribute.setBaseValue(ModConfig.get().world.underworld.monsterFollowRange);
        }
    }
}
