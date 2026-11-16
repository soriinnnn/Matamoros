package com.moros.client.world.portal;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class ClientPortalOverlayState {
    private static BlockState lastPortalState;

    private ClientPortalOverlayState() {}
    
    public static void onInitialize() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientPortalOverlayState.clear());
    }

    public static BlockState resolve(BlockState defaultBlockState) {
        Player player = Minecraft.getInstance().player;
        if (player == null || player.portalProcess == null) {
            return lastPortalState != null ? lastPortalState : defaultBlockState;
        }
        BlockState current = player.level().getBlockState(player.portalProcess.getEntryPosition());
        if (current.is(Blocks.NETHER_PORTAL)) {
            lastPortalState = current;
        }
        return lastPortalState != null ? lastPortalState : defaultBlockState;
    }

    public static void clear() {
        lastPortalState = null;
    }
}
