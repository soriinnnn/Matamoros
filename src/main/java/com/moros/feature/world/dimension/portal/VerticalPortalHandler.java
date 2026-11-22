package com.moros.feature.world.dimension.portal;

import com.moros.feature.world.dimension.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

public final class VerticalPortalHandler {
    private static final ThreadLocal<PortalDestination> EXPECTED_DESTINATION_PORTAL = new ThreadLocal<>();

    private VerticalPortalHandler() {}

    public static boolean isValidDimension(Level level) {
        ResourceKey<Level> dimension = level.dimension();
        return dimension == Level.OVERWORLD || dimension == ModDimensions.UNDERWORLD_LEVEL || dimension == Level.NETHER;
    }

    public static boolean isValidDestinationPortal(BlockState state) {
        if (!state.hasProperty(PortalStateProperties.DESTINATION)) {
            return false;
        }
        PortalDestination destination = state.getValue(PortalStateProperties.DESTINATION);
        PortalDestination expected = EXPECTED_DESTINATION_PORTAL.get();
        return expected == null || destination == expected;
    }

    public static BlockState applyPortalProperties(Level level, BlockPos blockPos, BlockState state) {
        if (!state.hasProperty(PortalStateProperties.ORIGIN) || !state.hasProperty(PortalStateProperties.DESTINATION)) {
            return state;
        }
        state = state.setValue(PortalStateProperties.ORIGIN, PortalOrigin.getOrigin(level));
        state = state.setValue(PortalStateProperties.DESTINATION, PortalDestination.getDestination(level, blockPos));
        return state;
    }

    public static DimensionTransition getDimensionTransition(ServerLevel level, Entity entity, BlockPos blockPos, DestinationPortalResolver portalResolver) {
        BlockState state = level.getBlockState(blockPos);
        if (!state.hasProperty(PortalStateProperties.ORIGIN) || !state.hasProperty(PortalStateProperties.DESTINATION)) {
            return null;
        }
        PortalOrigin origin = state.getValue(PortalStateProperties.ORIGIN);
        PortalDestination destination = state.getValue(PortalStateProperties.DESTINATION);
        if (destination == PortalDestination.SPAWN) {
            return createSpawnDimensionTransition(level.getServer().overworld(), entity.getRootVehicle());
        }
        return createDimensionTransition(level, origin, destination, entity, blockPos, portalResolver);
    }

    private static DimensionTransition createDimensionTransition(ServerLevel currentLevel, PortalOrigin origin, PortalDestination destination, Entity entity, BlockPos portalPos, DestinationPortalResolver destinationPortalResolver) {
        ServerLevel targetLevel = currentLevel.getServer().getLevel(PortalDestination.getDimension(destination));
        if (targetLevel == null) {
            return null;
        }
        WorldBorder worldBorder = targetLevel.getWorldBorder();
        BlockPos targetPos = worldBorder.clampToBounds(entity.getX(), getTargetY(targetLevel, origin, destination), entity.getZ());
        EXPECTED_DESTINATION_PORTAL.set(PortalDestination.getReturnDestination(origin));
        try {
            return destinationPortalResolver.resolve(targetLevel, entity, portalPos, targetPos, false, worldBorder);
        }
        finally {
            EXPECTED_DESTINATION_PORTAL.remove();
        }
    }

    private static double getTargetY(ServerLevel targetLevel, PortalOrigin origin, PortalDestination destination) {
        if (origin == PortalOrigin.OVERWORLD && destination == PortalDestination.UNDERWORLD || origin == PortalOrigin.UNDERWORLD && destination == PortalDestination.NETHER) {
            return Math.min(targetLevel.getMaxBuildHeight(), targetLevel.getMinBuildHeight() + targetLevel.getLogicalHeight()) - 1;
        }
        return targetLevel.getMinBuildHeight();
    }

    private static DimensionTransition createSpawnDimensionTransition(ServerLevel overworld, Entity entity) {
        ServerPlayer player = getPlayer(entity);
        if (player != null) {
            applySpawnDebuffs(player);
            SpawnTeleportTarget target = SpawnTeleportTarget.getTarget(overworld, player);
            return new DimensionTransition(overworld, target.pos(), Vec3.ZERO, target.yaw(), 0.0F, SpawnTeleportTarget.POST_TELEPORT);
        }
        return new DimensionTransition(overworld, entity, DimensionTransition.DO_NOTHING);
    }

    private static void applySpawnDebuffs(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 3, false, false, true));
    }

    private static ServerPlayer getPlayer(Entity entity) {
        if (entity instanceof ServerPlayer serverPlayer) {
            return serverPlayer;
        }
        for (Entity passenger : entity.getPassengers()) {
            if (passenger instanceof ServerPlayer serverPlayer) {
                return serverPlayer;
            }
        }
        return null;
    }
}
