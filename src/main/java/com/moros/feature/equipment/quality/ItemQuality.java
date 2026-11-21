package com.moros.feature.equipment.quality;

import com.mojang.serialization.Codec;
import com.moros.Matamoros;
import com.moros.config.ModConfig;
import com.moros.foundation.registry.ModDataComponents;
import com.moros.foundation.tag.ModTags;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public enum ItemQuality implements StringRepresentable {
    NORMAL(0, "normal", 1.0F, ChatFormatting.GRAY, "tooltip.matamoros.quality.normal"),
    FINE(1, "fine", 1.5F, ChatFormatting.GREEN, "tooltip.matamoros.quality.fine"),
    SUPERIOR(2, "superior", 2.0F, ChatFormatting.AQUA, "tooltip.matamoros.quality.superior"),
    EXCEPTIONAL(3, "exceptional", 2.5F, ChatFormatting.LIGHT_PURPLE, "tooltip.matamoros.quality.exceptional"),
    MASTERWORK(4, "masterwork", 3.0F, ChatFormatting.GOLD, "tooltip.matamoros.quality.masterwork");

    public static final Codec<ItemQuality> CODEC = StringRepresentable.fromEnum(ItemQuality::values);
    public static final IntFunction<ItemQuality> BY_ID = ByIdMap.continuous(ItemQuality::getLevel, ItemQuality.values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, ItemQuality> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, ItemQuality::getLevel);

    private final int level;
    private final String name;
    private final float multiplier;
    private final ChatFormatting color;
    private final String translationKey;

    ItemQuality(int level, String name, float multiplier, ChatFormatting color, String translationKey) {
        this.level = level;
        this.name = name;
        this.multiplier = multiplier;
        this.color = color;
        this.translationKey = translationKey;
    }

    public int getLevel() {
        return this.level;
    }

    public float getMultiplier() {
        return this.multiplier;
    }

    public ChatFormatting getColor() {
        return this.color;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    public Component getDisplayName() {
        return Component.translatable(this.translationKey).withStyle(this.color);
    }

    @Override @NotNull
    public String getSerializedName() {
        return this.name;
    }

    public int calculateMaxDamage(int baseMaxDamage) {
        return Math.round(baseMaxDamage * this.multiplier);
    }

    public int calculateXpCost(int baseMaxDamage) {
        float multiplier = ModConfig.get().equipment.quality.xpCostMultiplier;
        return Math.round(baseMaxDamage * multiplier * this.level);
    }

    public static ItemQuality fromLevel(int level) {
        if (level <= 0) {
            return NORMAL;
        }
        if (level >= 4) {
            return MASTERWORK;
        }
        return ItemQuality.values()[level];
    }
    
    public static boolean isQualifiable(ItemStack stack) {
        return stack.is(ModTags.Items.QUALIFIABLE);
    }

    public static boolean isRepairCrafting(CraftingContainer craftSlots) {
        if (craftSlots == null) {
            return false;
        }
        int count = 0;
        ItemStack first = ItemStack.EMPTY;
        for (int i = 0; i < craftSlots.getContainerSize(); i++) {
            ItemStack stack = craftSlots.getItem(i);
            if (!stack.isEmpty()) {
                count++;
                if (first.isEmpty()) {
                    first = stack;
                } 
                else if (!stack.is(first.getItem())) {
                    return false;
                }
            }
        }
        return count == 2 && isQualifiable(first);
    }

    public static ItemQuality getQuality(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.QUALITY, NORMAL);
    }

    public static void applyQuality(ItemStack stack, ItemQuality quality) {
        int baseDamage = stack.getItem().components().getOrDefault(DataComponents.MAX_DAMAGE, 0);
        if (baseDamage <= 0) {
            Matamoros.LOGGER.warn("Attempted to apply quality '{}' to item '{}' which has no durability", quality.getSerializedName(), stack.getItem());
            return;
        }
        if (quality == NORMAL) {
            stack.remove(ModDataComponents.QUALITY);
            stack.set(DataComponents.MAX_DAMAGE, baseDamage);
            return;
        }
        stack.set(ModDataComponents.QUALITY, quality);
        stack.set(DataComponents.MAX_DAMAGE, quality.calculateMaxDamage(baseDamage));
    }
}
