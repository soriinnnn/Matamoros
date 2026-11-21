package com.moros.feature.player.survival;

public interface PlayerFirstJoinAccess {
    boolean matamoros$hasJoinedBefore();
    void matamoros$setJoinedBefore(boolean joined);
    int matamoros$getSaturationTargetPlayTime();
    void matamoros$setSaturationTargetPlayTime(int playTime);
}
