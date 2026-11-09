package com.moros.player.survival;

import com.moros.config.ModConfig;
import com.moros.core.effect.ModEffects;
import com.moros.equipment.trait.MithrilTraits;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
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
        int updatedTimer = currentTimer + 1;
        if (updatedTimer >= interval) {
            player.heal(ModConfig.get().player.regen.healAmount);
            player.getFoodData().addExhaustion(ModConfig.get().player.regen.exhaustionCost);
            return 0;
        }
        return updatedTimer;
    }
}
