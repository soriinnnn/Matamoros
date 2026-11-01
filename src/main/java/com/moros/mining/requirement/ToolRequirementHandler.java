package com.moros.mining.requirement;

import com.moros.core.tag.ModTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class ToolRequirementHandler {
    private ToolRequirementHandler() {}

    public static HarvestLevel getItemHarvestLevel(ItemStack stack) {
        if (stack.isEmpty()) {
            return HarvestLevel.HAND;
        }
        if (stack.is(ModTags.Items.TOOL_HARVEST_LEVEL_5)) {
            return HarvestLevel.ADAMANTIUM;
        }
        if (stack.is(ModTags.Items.TOOL_HARVEST_LEVEL_4)) {
            return HarvestLevel.MITHRIL;
        }
        if (stack.is(ModTags.Items.TOOL_HARVEST_LEVEL_3)) {
            return HarvestLevel.IRON;
        }
        if (stack.is(ModTags.Items.TOOL_HARVEST_LEVEL_2)) {
            return HarvestLevel.COPPER;
        }
        if (stack.is(ModTags.Items.TOOL_HARVEST_LEVEL_1)) {
            return HarvestLevel.FLINT;
        }
        return HarvestLevel.HAND;
    }

    public static HarvestLevel getBlockHarvestLevel(BlockState state) {
        if (state.is(ModTags.Blocks.HARVEST_LEVEL_5)) {
            return HarvestLevel.ADAMANTIUM;
        }
        if (state.is(ModTags.Blocks.HARVEST_LEVEL_4)) {
            return HarvestLevel.MITHRIL;
        }
        if (state.is(ModTags.Blocks.HARVEST_LEVEL_3)) {
            return HarvestLevel.IRON;
        }
        if (state.is(ModTags.Blocks.HARVEST_LEVEL_2)) {
            return HarvestLevel.COPPER;
        }
        if (state.is(ModTags.Blocks.HARVEST_LEVEL_1)) {
            return HarvestLevel.FLINT;
        }
        return HarvestLevel.HAND;
    }

    public static boolean canHarvest(ItemStack tool, BlockState state) {
        HarvestLevel required = getBlockHarvestLevel(state);
        if (required == HarvestLevel.HAND && !state.requiresCorrectToolForDrops()) {
            return true;
        }
        HarvestLevel provided = getItemHarvestLevel(tool);
        if (!provided.canHarvest(required)) {
            return false;
        }
        if (state.requiresCorrectToolForDrops()) {
            return tool.isCorrectToolForDrops(state);
        }
        return true;
    }
}
