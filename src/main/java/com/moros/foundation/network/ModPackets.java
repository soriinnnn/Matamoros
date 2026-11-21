package com.moros.foundation.network;

import com.moros.Matamoros;
import com.moros.feature.workstation.crafting.time.CraftingProgressAccess;
import com.moros.feature.equipment.quality.ExperienceHelper;
import com.moros.feature.equipment.quality.ItemQuality;
import com.moros.mixin.inventory.ResultSlotAccessor;
import com.moros.feature.player.survival.PlayerJoinPenaltyHandler;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.PlayPayloadHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ModPackets {
    private ModPackets() {}
    
    public static void initialize() {
        PayloadTypeRegistry.playC2S().register(CycleQualityPayload.TYPE, CycleQualityPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(ToggleCraftingPayload.TYPE, ToggleCraftingPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(PlayerReadyPayload.TYPE, PlayerReadyPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(IllnessSyncPayload.TYPE, IllnessSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(GlobalDeathSoundPayload.TYPE, GlobalDeathSoundPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(SyncMoonPhasePayload.TYPE, SyncMoonPhasePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(CycleQualityPayload.TYPE, cycleQualityHandler);
        ServerPlayNetworking.registerGlobalReceiver(ToggleCraftingPayload.TYPE, toggleCraftingHandler);
        ServerPlayNetworking.registerGlobalReceiver(PlayerReadyPayload.TYPE, playerReadyHandler);
        Matamoros.LOGGER.info("Registered network packets");
    }

    private static final PlayPayloadHandler<CycleQualityPayload> cycleQualityHandler = (payload, context) -> {
        context.server().execute(() -> {
            ServerPlayer player = context.player();
            if (player.containerMenu.containerId != payload.containerId()) {
                return;
            }
            Slot slot = player.containerMenu.getSlot(0);
            if (!(slot instanceof ResultSlot resultSlot)) {
                return;
            }
            ItemStack stack = slot.getItem();
            if (stack.isEmpty() || !ItemQuality.isQualifiable(stack)) {
                return;
            }
            CraftingContainer craftSlots = ((ResultSlotAccessor) resultSlot).matamoros$getCraftSlots();
            if (ItemQuality.isRepairCrafting(craftSlots)) {
                return;
            }
            int baseDamage = stack.getItem().components().getOrDefault(DataComponents.MAX_DAMAGE, 0);
            int totalXp = ExperienceHelper.getPlayerTotalExperience(player);
            ItemQuality current = ItemQuality.getQuality(stack);
            ItemQuality next = ItemQuality.NORMAL;
            for (int level = current.getLevel() + 1; level <= 4; level++) {
                ItemQuality candidate = ItemQuality.fromLevel(level);
                int cost = candidate.calculateXpCost(baseDamage);
                if (totalXp >= cost) {
                    next = candidate;
                    break;
                }
            }
            ItemQuality.applyQuality(stack, next);
            player.containerMenu.broadcastChanges();
        });
    };

    private static final PlayPayloadHandler<ToggleCraftingPayload> toggleCraftingHandler = (payload, context) -> {
        context.server().execute(() -> {
            ServerPlayer player = context.player();
            if (player.containerMenu.containerId != payload.containerId()) {
                return;
            }
            if (!(player.containerMenu instanceof CraftingProgressAccess access)) {
                return;
            }
            if (access.matamoros$isCrafting()) {
                access.matamoros$stopCrafting();
            } 
            else {
                access.matamoros$startCrafting();
            }
        });
    };

    private static final PlayPayloadHandler<PlayerReadyPayload> playerReadyHandler = (payload, context) -> {
        context.server().execute(() -> {
            ServerPlayer player = context.player();
            PlayerJoinPenaltyHandler.playerReady(player);
        });
    };
}
