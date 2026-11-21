package com.moros.feature.equipment.item;

import com.moros.Matamoros;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class CompassInteractionHandler {
    private CompassInteractionHandler() {}

    public static void initialize() {
        UseItemCallback.EVENT.register(CompassInteractionHandler::onUse);
        Matamoros.LOGGER.info("Registered compass interaction handler");
    }

    private static InteractionResultHolder<ItemStack> onUse(Player player, Level level, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.COMPASS)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        Component direction = Component.translatable("direction.matamoros." + player.getDirection().getName());
        player.displayClientMessage(Component.translatable("message.matamoros.compass.coords", player.getBlockX(), player.getBlockY(), player.getBlockZ(), direction), true);
        return InteractionResultHolder.consume(stack);
    }
}
