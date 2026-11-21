package com.moros.feature.farming.milk.milking;

import com.moros.foundation.registry.ModItems;
import java.util.Optional;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum MilkContainer {
    BUCKET(Items.BUCKET, Items.MILK_BUCKET, 1.0F),
    BOWL(Items.BOWL, ModItems.MILK_BOWL, 0.25F);

    private final Item emptyItem;
    private final Item filledItem;
    private final float cooldownMultiplier;

    MilkContainer(Item emptyItem, Item filledItem, float cooldownMultiplier) {
        this.emptyItem = emptyItem;
        this.filledItem = filledItem;
        this.cooldownMultiplier = cooldownMultiplier;
    }

    public Item getEmptyItem() {
        return this.emptyItem;
    }

    public Item getFilledItem() {
        return this.filledItem;
    }

    public float getCooldownMultiplier() {
        return this.cooldownMultiplier;
    }

    public int calculateCooldown(int baseCooldown) {
        return Math.round(baseCooldown * this.cooldownMultiplier);
    }

    public static Optional<MilkContainer> fromStack(ItemStack stack) {
        if (stack.is(Items.BUCKET)) {
            return Optional.of(BUCKET);
        }
        if (stack.is(Items.BOWL)) {
            return Optional.of(BOWL);
        }
        return Optional.empty();
    }
}
