package com.moros.feature.world.moon;

import com.moros.foundation.network.SyncMoonPhasePayload;
import com.moros.feature.world.TimeHelper;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

public class MoonSavedData extends SavedData {
    private static final String DATA_NAME = "matamoros_moon";

    private MoonPhaseType currentPhase = MoonPhaseType.FULL_MOON;
    private long lastCheckedDay = -1L;
    private boolean forced = false;

    public MoonSavedData() {}

    public static SavedData.Factory<MoonSavedData> factory() {
        return new SavedData.Factory<>(MoonSavedData::new, MoonSavedData::load, null);
    }

    public static MoonSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(factory(), DATA_NAME);
    }

    public static MoonSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        MoonSavedData data = new MoonSavedData();
        String phaseName = tag.getString("Phase");
        try {
            data.currentPhase = MoonPhaseType.valueOf(phaseName);
        } 
        catch (IllegalArgumentException e) {
            data.currentPhase = MoonPhaseType.FULL_MOON;
        }
        data.lastCheckedDay = tag.getLong("LastCheckedDay");
        data.forced = tag.getBoolean("Forced");
        return data;
    }

    @Override @NotNull
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putString("Phase", this.currentPhase.name());
        tag.putLong("LastCheckedDay", this.lastCheckedDay);
        tag.putBoolean("Forced", this.forced);
        return tag;
    }

    public MoonPhaseType getCurrentPhase() {
        return this.currentPhase;
    }

    public void update(ServerLevel level) {
        long currentDay = TimeHelper.getDay(level.getDayTime());
        if (currentDay == this.lastCheckedDay && !this.forced) {
            return;
        }

        this.lastCheckedDay = currentDay;
        if (this.forced) {
            return;
        }
        
        MoonPhaseType newPhase = MoonCycleCalculator.calculate(level.getDayTime());
        if (newPhase != this.currentPhase) {
            this.currentPhase = newPhase;
            setDirty();
            syncToAll(level);
        }
    }

    public void forcePhase(ServerLevel level, MoonPhaseType phase) {
        this.currentPhase = phase;
        this.forced = true;
        setDirty();
        syncToAll(level);
    }

    public void clearForced(ServerLevel level) {
        this.currentPhase = MoonCycleCalculator.calculate(level.getDayTime());
        this.lastCheckedDay = TimeHelper.getDay(level.getDayTime());
        this.forced = false;
        setDirty();
        syncToAll(level);
    }

    public void syncToPlayer(ServerPlayer player) {
        ServerPlayNetworking.send(player, new SyncMoonPhasePayload(this.currentPhase));
    }

    public void syncToAll(ServerLevel level) {
        SyncMoonPhasePayload payload = new SyncMoonPhasePayload(this.currentPhase);
        for (ServerPlayer player : level.players()) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
