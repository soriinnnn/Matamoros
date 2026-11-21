package com.moros.feature.equipment.trait;

import com.moros.config.ModConfig;
import com.moros.feature.equipment.material.ModMaterialTiers;
import com.moros.foundation.util.ModColors;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

public final class AdamantiumTraits {
    private AdamantiumTraits() {}

    public static InteractionResultHolder<ItemStack> useHoe(Level level, Player player, InteractionHand hand, Tier tier) {
        if (tier != ModMaterialTiers.ADAMANTIUM) {
            return null;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            return InteractionResultHolder.pass(stack);
        }
        int cooldown = ModConfig.get().traits.adamantium.hoeCooldownTicks;
        int duration = ModConfig.get().traits.adamantium.hoeSpeedDurationTicks;
        player.getCooldowns().addCooldown(stack.getItem(), cooldown);
        if (!level.isClientSide()) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, 0, false, false, true));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static void appendHoeHoverText(ItemStack stack, Tier tier, List<Component> tooltipComponents) {
        if (tier != ModMaterialTiers.ADAMANTIUM) {
            return;
        }
        int seconds = ModConfig.get().traits.adamantium.hoeSpeedDurationTicks / 20;
        tooltipComponents.add(Component.translatable("item.matamoros.adamantium_hoe.tooltip", seconds).withColor(ModColors.CELESTIAL));
    }
}
