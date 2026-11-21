package com.moros.feature.player.survival;

import com.moros.config.ModConfig;
import com.moros.foundation.registry.ModEffects;
import com.moros.foundation.registry.ModEnchantments;
import com.moros.feature.equipment.trait.MithrilTraits;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameRules;

public final class PlayerRegenHandler {
    private PlayerRegenHandler() {}

    public static int tick(Player player, int currentTimer) {
        if (player.level().isClientSide()) {
            return currentTimer;
        }
        if (player.level().getDifficulty() == Difficulty.PEACEFUL || !player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)) {
            return 0;
        }
        if (!player.isHurt() || player.getFoodData().getFoodLevel() <= ModConfig.get().player.hunger.minFoodToSprint) {
            return 0;
        }
        int interval = ModConfig.get().player.regen.intervalTicks;
        if (player.hasEffect(ModEffects.MALNUTRITION)) {
            interval = Math.round(interval * ModConfig.get().player.nutrition.malnutrition.regenIntervalFactor);
        }
        if (MithrilTraits.isWearingMithrilChestplate(player)) {
            interval = Math.round(interval * ModConfig.get().traits.mithril.regenIntervalMultiplier);
        }
        if (getEnchantmentLevel(player.getItemBySlot(EquipmentSlot.CHEST), ModEnchantments.VITALITY) != 0) {
            interval = Math.round(interval * ModConfig.get().equipment.vitalityRegenIntervalMultiplier);
        }
        int updatedTimer = currentTimer + 1;
        if (updatedTimer >= interval) {
            player.heal(ModConfig.get().player.regen.healAmount);
            player.getFoodData().addExhaustion(ModConfig.get().player.regen.exhaustionCost);
            return 0;
        }
        return updatedTimer;
    }

    private static int getEnchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantmentKey) {
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getKey().is(enchantmentKey)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }
}
