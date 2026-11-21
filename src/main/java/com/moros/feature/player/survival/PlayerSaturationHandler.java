package com.moros.feature.player.survival;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class PlayerSaturationHandler {
    private static final int SATURATION_DURATION_TICKS = 24000;

    private PlayerSaturationHandler() {}

    public static void tick(ServerPlayer player) {
        if (!(player instanceof PlayerFirstJoinAccess access)) {
            return;
        }
        int target = access.matamoros$getSaturationTargetPlayTime();
        if (target <= 0 || player.hasEffect(MobEffects.SATURATION)) {
            return;
        }
        int current = player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
        int remaining = target - current;
        if (remaining <= 0) {
            access.matamoros$setSaturationTargetPlayTime(-1);
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, remaining, 0, false, false, false));
    }

    public static void applyFirstJoinSaturation(ServerPlayer player) {
        if (!(player instanceof PlayerFirstJoinAccess access)) {
            return;
        }
        int current = player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
        access.matamoros$setSaturationTargetPlayTime(current + SATURATION_DURATION_TICKS);
    }

    public static boolean isInitialSaturationActive(ServerPlayer player) {
        if (!(player instanceof PlayerFirstJoinAccess access)) {
            return false;
        }
        int target = access.matamoros$getSaturationTargetPlayTime();
        if (target <= 0) {
            return false;
        }
        int current = player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
        return current < target;
    }
}
