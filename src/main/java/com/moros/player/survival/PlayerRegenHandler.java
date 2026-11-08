package com.moros.player.survival;

import com.moros.Matamoros;
import com.moros.config.ModConfig;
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
        if (!player.isHurt() || player.getFoodData().getFoodLevel() <= ModConfig.get().player.minFoodToSprint) {
            return 0;
        }
        int interval = ModConfig.get().player.naturalRegenIntervalTicks;
        if (MithrilTraits.isWearingMithrilChestplate(player)) {
            interval = Math.round(interval * ModConfig.get().traits.mithril.regenIntervalMultiplier);
        }
        int updatedTimer = currentTimer + 1;
        if (updatedTimer >= interval) {
            player.heal(ModConfig.get().player.naturalRegenHealAmount);
            player.causeFoodExhaustion(ModConfig.get().player.naturalRegenExhaustionCost);
            return 0;
        }
        return updatedTimer;
    }
}
