package com.moros.feature.world.dimension.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

public record SpawnTeleportTarget(Vec3 pos, float yaw) {
    public static final DimensionTransition.PostDimensionTransition POST_TELEPORT = entity -> {
        for (Entity passenger : entity.getPassengers()) {
            if (passenger instanceof ServerPlayer player) {
                player.connection.send(new ClientboundMoveVehiclePacket(entity));
            }
        }
    };

    public static SpawnTeleportTarget getTarget(ServerLevel overworld, ServerPlayer player) {
        Vec3 targetPos = null;
        float targetYaw = 0.0F;
        if (player.getRespawnDimension() == Level.OVERWORLD) {
            DimensionTransition transition = player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
            if (!transition.missingRespawnBlock()) {
                targetPos = transition.pos();
                targetYaw = transition.yRot();
            }
        }
        if (targetPos == null) {
            BlockPos spawnPos = player.adjustSpawnLocation(overworld, overworld.getSharedSpawnPos());
            targetPos = Vec3.atBottomCenterOf(spawnPos);
            targetYaw = player.getYRot();
        }
        return new SpawnTeleportTarget(targetPos, targetYaw);
    }
}
