package com.moros.feature.equipment.tool.requirement;

import com.moros.config.ModConfig;
import com.moros.config.ToolsConfig;
import com.moros.foundation.tag.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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

    public static boolean isBlockMineableByAnyTool(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                || state.is(BlockTags.MINEABLE_WITH_AXE)
                || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                || state.is(BlockTags.MINEABLE_WITH_HOE);
    }

    public static boolean isIncorrectToolForBlock(ItemStack tool, BlockState state) {
        if (!isBlockMineableByAnyTool(state)) {
            return false;
        }
        return tool.getDestroySpeed(state) <= 1.0F;
    }

    public static int getMiningWear(ItemStack tool, BlockState state, Level level, BlockPos pos) {
        float destroySpeed = state.getDestroySpeed(level, pos);
        if (destroySpeed <= 0.0F) {
            return 0;
        }
        ToolsConfig.HardnessWear wearConfig = ModConfig.get().tools.mining.wear;
        int baseWear;
        if (destroySpeed <= wearConfig.softThreshold) {
            baseWear = wearConfig.soft;
        } 
        else if (destroySpeed <= wearConfig.standardThreshold) {
            baseWear = wearConfig.standard;
        } 
        else if (destroySpeed <= wearConfig.hardThreshold) {
            baseWear = wearConfig.hard;
        } 
        else {
            baseWear = wearConfig.veryHard;
        }
        if (isIncorrectToolForBlock(tool, state)) {
            baseWear *= wearConfig.incorrectToolMultiplier;
        }
        return baseWear;
    }
}
