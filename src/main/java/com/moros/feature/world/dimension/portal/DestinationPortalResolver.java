package com.moros.feature.world.dimension.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.DimensionTransition;
import org.jetbrains.annotations.Nullable;

@FunctionalInterface
public interface DestinationPortalResolver {
    @Nullable
    DimensionTransition resolve(ServerLevel targetLevel, Entity entity, BlockPos portalPos, BlockPos targetPos, boolean isTargetNether, WorldBorder worldBorder);
}
