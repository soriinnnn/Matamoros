package com.moros.feature.workstation.anvil.durability;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

public class AnvilSavedData extends SavedData {
    private static final String DATA_NAME = "matamoros_anvils";
    private final Map<BlockPos, Integer> durabilities = new HashMap<>();

    public AnvilSavedData() {}

    public static SavedData.Factory<AnvilSavedData> factory() {
        return new SavedData.Factory<>(AnvilSavedData::new, AnvilSavedData::load, null);
    }

    public static AnvilSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(factory(), DATA_NAME);
    }

    public static AnvilSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        AnvilSavedData data = new AnvilSavedData();
        ListTag list = tag.getList("anvils", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            BlockPos pos = new BlockPos(entry.getInt("x"), entry.getInt("y"), entry.getInt("z"));
            int durability = entry.getInt("durability");
            data.durabilities.put(pos, durability);
        }
        return data;
    }

    @Override @NotNull
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<BlockPos, Integer> entry : durabilities.entrySet()) {
            CompoundTag anvilTag = new CompoundTag();
            anvilTag.putInt("x", entry.getKey().getX());
            anvilTag.putInt("y", entry.getKey().getY());
            anvilTag.putInt("z", entry.getKey().getZ());
            anvilTag.putInt("durability", entry.getValue());
            list.add(anvilTag);
        }
        tag.put("anvils", list);
        return tag;
    }

    public int getDurability(BlockPos pos) {
        return durabilities.getOrDefault(pos, -1);
    }

    public void setDurability(BlockPos pos, int durability) {
        durabilities.put(pos, durability);
        setDirty();
    }

    public void remove(BlockPos pos) {
        if (durabilities.remove(pos) != null) {
            setDirty();
        }
    }
}
