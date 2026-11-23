package com.moros.feature.player.death;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

public class WorldDeathData extends SavedData {
    private static final String DATA_NAME = "matamoros_world_deaths";
    private int deaths = 0;
    private boolean dragonKilled = false;

    public WorldDeathData() {}

    public static SavedData.Factory<WorldDeathData> factory() {
        return new SavedData.Factory<>(WorldDeathData::new, WorldDeathData::load, null);
    }

    public static WorldDeathData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(factory(), DATA_NAME);
    }

    public static WorldDeathData load(CompoundTag tag, HolderLookup.Provider registries) {
        WorldDeathData data = new WorldDeathData();
        data.deaths = tag.getInt("deaths");
        data.dragonKilled = tag.getBoolean("dragonKilled");
        return data;
    }

    @Override @NotNull
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("deaths", this.deaths);
        tag.putBoolean("dragonKilled", this.dragonKilled);
        return tag;
    }

    public int getDeaths() {
        return this.deaths;
    }

    public void incrementDeaths() {
        this.deaths++;
        this.setDirty();
    }

    public boolean isDragonKilled() {
        return this.dragonKilled;
    }

    public void setDragonKilled(boolean dragonKilled) {
        this.dragonKilled = dragonKilled;
        this.setDirty();
    }
}
