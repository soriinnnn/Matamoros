package com.moros.feature.workstation.anvil.tier;

import com.moros.foundation.tag.ModTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public enum AnvilTier {
    IRON(0),
    MITHRIL(1),
    ADAMANTIUM(2);

    private final int level;

    AnvilTier(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    public static AnvilTier fromBlockState(BlockState state) {
        if (state == null) {
            return IRON;
        }
        if (state.is(ModTags.Blocks.ADAMANTIUM_ANVILS)) {
            return ADAMANTIUM;
        }
        if (state.is(ModTags.Blocks.MITHRIL_ANVILS)) {
            return MITHRIL;
        }
        return IRON;
    }

    public boolean canWork(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        if (this.level < 2 && stack.is(ModTags.Items.ANVIL_TIER_2)) {
            return false;
        }
        if (this.level < 1 && stack.is(ModTags.Items.ANVIL_TIER_1)) {
            return false;
        }
        return true;
    }

    public boolean canWork(ItemStack input1, ItemStack input2) {
        return canWork(input1) && canWork(input2);
    }
}
