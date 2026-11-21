package com.moros.feature.workstation.enchanting.tier;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum EnchantingTier implements StringRepresentable {
    EMERALD(15, 15, "emerald"),
    DIAMOND(30, 31, "diamond");

    public static final Codec<EnchantingTier> CODEC = StringRepresentable.fromEnum(EnchantingTier::values);

    private final int maxBookshelves;
    private final int maxEnchantmentLevel;
    private final String name;

    EnchantingTier(int maxBookshelves, int maxEnchantmentLevel, String name) {
        this.maxBookshelves = maxBookshelves;
        this.maxEnchantmentLevel = maxEnchantmentLevel;
        this.name = name;
    }

    public int getMaxBookshelves() {
        return maxBookshelves;
    }

    public int getMaxEnchantmentLevel() {
        return maxEnchantmentLevel;
    }

    @Override @NotNull
    public String getSerializedName() {
        return name;
    }

    public static EnchantingTier of(int ordinal) {
        if (ordinal < 0 || ordinal >= values().length) {
            return DIAMOND;
        }
        return values()[ordinal];
    }
}
