package com.moros.feature.entity.animal.health;

import com.moros.config.ModConfig;
import com.moros.foundation.network.IllnessSyncPayload;
import com.moros.foundation.tag.ModTags;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;

public final class AnimalHealthHandler {
    private AnimalHealthHandler() {}

    public static void initialize() {
        EntityTrackingEvents.START_TRACKING.register((entity, player) -> {
            if (entity instanceof Animal animal && animal.getType().is(ModTags.EntityTypes.REQUIRES_WELFARE) && animal instanceof AnimalHealthAccess access) {
                ServerPlayNetworking.send(player, new IllnessSyncPayload(animal.getId(), access.matamoros$isIll()));
            }
        });
    }

    public static boolean isIll(Animal animal) {
        if (animal instanceof AnimalHealthAccess access) {
            return access.matamoros$isIll();
        }
        return false;
    }

    public static void tick(Animal animal, AnimalHealthState state) {
        if (animal.level().isClientSide() || !animal.isAlive()) {
            return;
        }
        if (!animal.getType().is(ModTags.EntityTypes.REQUIRES_WELFARE)) {
            return;
        }
        int timer = state.getCheckTimer();
        if (timer > 0) {
            state.setCheckTimer(timer - 1);
            if (state.isIll() && animal.isBaby()) {
                animal.setAge(animal.getAge() - 1);
            }
            return;
        }
        if (!animal.onGround()) {
            return;
        }
        state.setCheckTimer(ModConfig.get().animals.welfare.scanIntervalTicks);
        performCheck(animal, state);
    }

    public static InteractionResult handleDiagnostics(Animal animal, Player player, InteractionHand hand) {
        if (!(animal instanceof AnimalHealthAccess access)) {
            return null;
        }
        if (!animal.getType().is(ModTags.EntityTypes.REQUIRES_WELFARE)) {
            return null;
        }
        if (!player.isCrouching() || hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty()) {
            return null;
        }
        if (animal.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        AnimalHealthState state = access.matamoros$getHealthState();
        displayHealthStatus(player, state);
        return InteractionResult.CONSUME;
    }

    public static void syncIllnessToTracking(Animal animal, boolean isIll) {
        IllnessSyncPayload payload = new IllnessSyncPayload(animal.getId(), isIll);
        for (ServerPlayer player : PlayerLookup.tracking(animal)) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    private static void performCheck(Animal animal, AnimalHealthState state) {
        boolean water = EnvironmentScanner.canReachWater(animal, ModConfig.get().animals.welfare.scanRadius);
        boolean food = EnvironmentScanner.canReachFood(animal, ModConfig.get().animals.welfare.scanRadius);
        boolean turf = EnvironmentScanner.isStandingOnTurf(animal);

        state.setWaterLackTimes(water ? 0 : state.getWaterLackTimes() + 1);
        state.setGrassLackTimes(food ? 0 : state.getGrassLackTimes() + 1);
        state.setTurfLackTimes(turf ? 0 : state.getTurfLackTimes() + 1);

        boolean wasIll = state.isIll();
        state.updateIllness(ModConfig.get().animals.welfare.maxLackTolerance);
        if (state.isIll() != wasIll) {
            syncIllnessToTracking(animal, state.isIll());
        }
    }

    private static void displayHealthStatus(Player player, AnimalHealthState state) {
        if (!state.isIll()) {
            player.displayClientMessage(Component.translatable("message.matamoros.animal_health.healthy").withStyle(ChatFormatting.GREEN), true);
            return;
        }
        Component reason = getPrimaryReason(state);
        if (reason != null) {
            MutableComponent message = Component.translatable("message.matamoros.animal_health.ill").withStyle(ChatFormatting.RED)
                .append(Component.literal(" - ").withStyle(ChatFormatting.RED))
                .append(reason.copy().withStyle(ChatFormatting.RED));
            player.displayClientMessage(message, true);
        } 
        else {
            player.displayClientMessage(Component.translatable("message.matamoros.animal_health.ill").withStyle(ChatFormatting.RED), true);
        }
    }

    private static Component getPrimaryReason(AnimalHealthState state) {
        int water = state.getWaterLackTimes();
        int food = state.getGrassLackTimes();
        int turf = state.getTurfLackTimes();
        if (water >= turf && water >= food && water > 0) {
            return Component.translatable("message.matamoros.animal_health.water_lack");
        }
        if (food >= turf && food > 0) {
            return Component.translatable("message.matamoros.animal_health.food_lack");
        }
        if (turf > 0) {
            return Component.translatable("message.matamoros.animal_health.turf_lack");
        }
        return null;
    }
}
