package com.moros.feature.equipment.item;

import com.moros.Matamoros;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.moon.MoonPhaseType;
import com.moros.feature.world.moon.MoonSavedData;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class ClockInteractionHandler {
    private ClockInteractionHandler() {}

    public static void initialize() {
        UseItemCallback.EVENT.register(ClockInteractionHandler::onUse);
        Matamoros.LOGGER.info("Registered clock interaction handler");
    }

    private static InteractionResultHolder<ItemStack> onUse(Player player, Level level, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.CLOCK)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        if (level.dimension() != Level.OVERWORLD) {
            player.displayClientMessage(Component.translatable("message.matamoros.clock.unknown").withStyle(ChatFormatting.OBFUSCATED), true);
            return InteractionResultHolder.consume(stack);
        }
        
        ServerLevel serverLevel = (ServerLevel) level;
        long dayTime = level.getDayTime();
        
        int hours = TimeHelper.ticksToHours(dayTime);
        int minutes = TimeHelper.ticksToMinutes(dayTime);
        long day = TimeHelper.getCalendarDay(dayTime) + 1L;
        MoonPhaseType phase = MoonSavedData.get(serverLevel).getCurrentPhase();
        
        String timeFormatted = String.format("%02d:%02d", hours, minutes);
        Component moonComponent = Component.translatable("moon_phase.matamoros." + phase.name().toLowerCase());
        player.displayClientMessage(Component.translatable("message.matamoros.clock.info", timeFormatted, day, moonComponent), true);
        
        return InteractionResultHolder.consume(stack);
    }
}
