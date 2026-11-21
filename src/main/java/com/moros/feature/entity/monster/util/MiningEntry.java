package com.moros.feature.entity.monster.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class MiningEntry {
    private static final float MIN_BLOCK_PROGRESS_REQUIRED = 40.0F;
    private static final float BASE_BLOCK_PROGRESS_REQUIRED = 400.0F;
    private static final int HAND_MINING_PROGRESS_PER_TICK = 2;
    private static final int TOOL_MINING_PROGRESS_PER_TICK = 4;

    private int progress;
    private long lastUpdateTick;
    private final int requiredProgress;
    private int lastContributorId = -1;

    public MiningEntry(int progress, int requiredProgress, long lastUpdateTick) {
        this.progress = progress;
        this.lastUpdateTick = lastUpdateTick;
        this.requiredProgress = requiredProgress;
    }

    public int getProgress() {
        return this.progress;
    }

    public long lastUpdateTick() {
        return this.lastUpdateTick;
    }

    public int getRequiredProgress() {
        return this.requiredProgress;
    }
    
    public void setProgress(int progress) {
        this.progress = progress;
    }

    public void setLastUpdateTick(long lastUpdateTick) {
        this.lastUpdateTick = lastUpdateTick;
    }

    public int getLastContributorId() {
        return this.lastContributorId;
    }

    public void setLastContributorId(int lastContributorId) {
        this.lastContributorId = lastContributorId;
    }

    public void addProgress(int delta, long gameTime) {
        this.progress += delta;
        this.lastUpdateTick = gameTime;
    }

    public void addProgress(int delta, long gameTime, int breakerId) {
        this.progress += delta;
        this.lastUpdateTick = gameTime;
        this.lastContributorId = breakerId;
    }

    public static int getProgress(Mob mob, BlockState state) {
        return mob.getMainHandItem().isCorrectToolForDrops(state) ? TOOL_MINING_PROGRESS_PER_TICK : HAND_MINING_PROGRESS_PER_TICK;
    }

    public static int getRequiredProgress(Level level, BlockPos pos, BlockState state) {
        float hardness = Math.max(0.1F, state.getDestroySpeed(level, pos));
        return Math.round(Math.max(MIN_BLOCK_PROGRESS_REQUIRED, hardness * BASE_BLOCK_PROGRESS_REQUIRED));
    }
}
