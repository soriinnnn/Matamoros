package com.moros.feature.entity.animal.health;

import com.moros.config.ModConfig;
import net.minecraft.nbt.CompoundTag;

public class AnimalHealthState {
    private int checkTimer = ModConfig.get().animals.welfare.scanIntervalTicks;
    private int grassLackTimes = 0;
    private int waterLackTimes = 0;
    private int turfLackTimes = 0;
    private boolean ill = false;

    public int getCheckTimer() {
        return this.checkTimer;
    }

    public void setCheckTimer(int checkTimer) {
        this.checkTimer = checkTimer;
    }

    public int getGrassLackTimes() {
        return this.grassLackTimes;
    }

    public void setGrassLackTimes(int grassLackTimes) {
        this.grassLackTimes = grassLackTimes;
    }

    public int getWaterLackTimes() {
        return this.waterLackTimes;
    }

    public void setWaterLackTimes(int waterLackTimes) {
        this.waterLackTimes = waterLackTimes;
    }

    public int getTurfLackTimes() {
        return this.turfLackTimes;
    }

    public void setTurfLackTimes(int turfLackTimes) {
        this.turfLackTimes = turfLackTimes;
    }

    public boolean isIll() {
        return this.ill;
    }

    public void setIll(boolean ill) {
        this.ill = ill;
    }

    public void updateIllness(int maxTolerance) {
        this.ill = this.grassLackTimes >= maxTolerance || this.waterLackTimes >= maxTolerance || this.turfLackTimes >= maxTolerance;
    }

    public void save(CompoundTag tag) {
        tag.putInt("matamoros:welfare_timer", this.checkTimer);
        tag.putInt("matamoros:grass_lack", this.grassLackTimes);
        tag.putInt("matamoros:water_lack", this.waterLackTimes);
        tag.putInt("matamoros:turf_lack", this.turfLackTimes);
        tag.putBoolean("matamoros:is_ill", this.ill);
    }

    public void load(CompoundTag tag) {
        if (tag.contains("matamoros:welfare_timer")) {
            this.checkTimer = tag.getInt("matamoros:welfare_timer");
        }
        if (tag.contains("matamoros:grass_lack")) {
            this.grassLackTimes = tag.getInt("matamoros:grass_lack");
        }
        if (tag.contains("matamoros:water_lack")) {
            this.waterLackTimes = tag.getInt("matamoros:water_lack");
        }
        if (tag.contains("matamoros:turf_lack")) {
            this.turfLackTimes = tag.getInt("matamoros:turf_lack");
        }
        if (tag.contains("matamoros:is_ill")) {
            this.ill = tag.getBoolean("matamoros:is_ill");
        }
    }
}
