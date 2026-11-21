package com.moros.feature.player.nutrition;

import com.moros.config.ModConfig;
import com.moros.foundation.registry.ModEffects;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

public final class PlayerNutritionHandler {
    public static final int DEFAULT_PHYTONUTRIENT_TICKS = 72000;
    public static final int DEFAULT_SUGAR_TICKS = 0;
    public static final int INVALID_DIABETES_STAGE = -1;

    private PlayerNutritionHandler() {}

    public static int getDiabetesStage(int sugar) {
        int[] thresholds = ModConfig.get().player.nutrition.sugar.diabetesStageThresholds;
        for (int i = thresholds.length - 1; i >= 0; i--) {
            if (sugar >= thresholds[i]) {
                return i;
            }
        }
        return INVALID_DIABETES_STAGE;
    }

    public static void onEat(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty() || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (!(player instanceof PlayerNutritionAccess)) {
            return;
        }
        addPhytonutrient(player, stack);
        addSugar(player, stack);
    }

    public static void tick(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            removeEffect(player, ModEffects.MALNUTRITION);
            removeEffect(player, ModEffects.DIABETES);
            return;
        }
        if (!(player instanceof PlayerNutritionAccess access)) {
            return;
        }
        updateNutrition(player);
        updateMalnutritionEffect(player, access.matamoros$getPhytonutrients());
        updateSugarEffect(player, access.matamoros$getSugar());
    }

    private static void addPhytonutrient(ServerPlayer player, ItemStack stack) {
        PlayerNutritionAccess access = (PlayerNutritionAccess) player;
        int ticks = FoodNutritionResolver.getPhytonutrientTicks(stack);
        if (ticks == 0) {
            return;
        }
        int currentTicks = access.matamoros$getPhytonutrients();
        access.matamoros$setPhytonutrients(Math.clamp(currentTicks + ticks, 0, ModConfig.get().player.nutrition.phytonutrients.max));
    }

    private static void addSugar(ServerPlayer player, ItemStack stack) {
        PlayerNutritionAccess access = (PlayerNutritionAccess) player;
        int ticks = FoodNutritionResolver.getSugarTicks(stack);
        if (ticks == 0) {
            return;
        }
        int currentTicks = access.matamoros$getSugar();
        access.matamoros$setSugar(Math.clamp(currentTicks + ticks, 0, ModConfig.get().player.nutrition.sugar.max));
        tryApplyDiabetesEffects(player);
    }

    private static void tryApplyDiabetesEffects(ServerPlayer player) {
        PlayerNutritionAccess access = (PlayerNutritionAccess) player;
        int stage = getDiabetesStage(access.matamoros$getSugar());
        if (stage == INVALID_DIABETES_STAGE) {
            return;
        }
        addEffect(player, MobEffects.POISON, 100, 0);
        addEffect(player, MobEffects.CONFUSION, 600, 0);
        if (stage >= 2) {
            addEffect(player, MobEffects.WEAKNESS, 600, 0);
        }
        if (stage >= 3) {
            addEffect(player, MobEffects.BLINDNESS, 1200, 0);
        }
    }
    
    private static void updateNutrition(ServerPlayer player) {
        PlayerNutritionAccess access = (PlayerNutritionAccess) player;
        if (player.hasEffect(MobEffects.SATURATION) || player.level().getDifficulty() == Difficulty.PEACEFUL) {
            access.matamoros$setPhytonutrients(Math.max(access.matamoros$getPhytonutrients(), DEFAULT_PHYTONUTRIENT_TICKS));
            access.matamoros$setSugar(DEFAULT_SUGAR_TICKS);
            return;
        }
        int phytoTicks = access.matamoros$getPhytonutrients();
        if (phytoTicks > 0) {
            access.matamoros$setPhytonutrients(phytoTicks - 1);
        }
        int sugarTicks = access.matamoros$getSugar();
        if (sugarTicks > 0) {
            access.matamoros$setSugar(sugarTicks - 1);
        }
    }
    
    private static void updateMalnutritionEffect(ServerPlayer player, int phytoTicks) {
        if (phytoTicks < ModConfig.get().player.nutrition.malnutrition.threshold) {
            int amplifier = phytoTicks > 0 ? 0 : 1;
            addEffect(player, ModEffects.MALNUTRITION, MobEffectInstance.INFINITE_DURATION, amplifier);
        }
        else {
            removeEffect(player, ModEffects.MALNUTRITION);
        }
    }
    
    private static void updateSugarEffect(ServerPlayer player, int sugarTicks) {
        int stage = getDiabetesStage(sugarTicks);
        if (stage != INVALID_DIABETES_STAGE) {
            addEffect(player, ModEffects.DIABETES, MobEffectInstance.INFINITE_DURATION, stage);
        }
        else {
            removeEffect(player, ModEffects.DIABETES);
        }
    }

    private static void addEffect(ServerPlayer player, Holder<MobEffect> effect, int duration, int amplifier) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false, true));
            return;
        }
        if (current.getAmplifier() != amplifier) {
            player.removeEffect(effect);
            player.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false, true));
            return;
        }
        if (!current.isInfiniteDuration() && (duration == MobEffectInstance.INFINITE_DURATION || current.getDuration() < duration)) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false, true));
        }
    }

    private static void removeEffect(ServerPlayer player, Holder<MobEffect> effect) {
        MobEffectInstance current = player.getEffect(effect);
        if (current != null) {
            player.removeEffect(effect);
        }
    }
}
