package com.moros.feature.workstation.crafting.tier;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

public enum CraftingTier implements StringRepresentable {
    HAND(0, 1.0F, "container.crafting", "hand"),
    FLINT(1, 1.0F, "container.flint_crafting", "flint"),
    COPPER(2, 0.7F, "container.copper_crafting", "copper"),
    SILVER(2, 0.7F, "container.silver_crafting", "silver"),
    IRON(3, 0.5F, "container.iron_crafting", "iron"),
    MITHRIL(4, 0.3F, "container.mithril_crafting", "mithril"),
    ADAMANTIUM(5, 0.1F, "container.adamantium_crafting", "adamantium");

    public static final Codec<CraftingTier> CODEC = StringRepresentable.fromEnum(CraftingTier::values);

    private final int level;
    private final float timeMultiplier;
    private final String translationKey;
    private final String name;

    CraftingTier(int level, float timeMultiplier, String translationKey, String name) {
        this.level = level;
        this.timeMultiplier = timeMultiplier;
        this.translationKey = translationKey;
        this.name = name;
    }

    public int getLevel() {
        return level;
    }

    public float getTimeMultiplier() {
        return timeMultiplier;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public Component getDisplayName() {
        return Component.translatable(translationKey);
    }

    public boolean isHand() {
        return this == HAND;
    }

    public static CraftingTier of(Block block) {
        if (block == Blocks.CRAFTING_TABLE) {
            return IRON;
        }
        if (block instanceof TieredCraftingTable tiered) {
            return tiered.getTier();
        }
        return HAND;
    }

    @Override @NotNull
    public String getSerializedName() {
        return name;
    }
}
