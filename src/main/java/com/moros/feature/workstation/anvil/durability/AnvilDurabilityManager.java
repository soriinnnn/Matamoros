package com.moros.feature.workstation.anvil.durability;

import com.moros.config.AnvilConfig;
import com.moros.config.ModConfig;
import com.moros.foundation.registry.ModBlocks;
import com.moros.foundation.tag.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

public final class AnvilDurabilityManager {
    private AnvilDurabilityManager() {}

    public static boolean isAnvil(BlockState state) {
        return state.is(BlockTags.ANVIL);
    }
    
    public static boolean isDamaged(BlockState state) {
        return state.is(ModTags.Blocks.DAMAGED_ANVILS);
    }
    
    public static boolean isChipped(BlockState state) {
        return state.is(ModTags.Blocks.CHIPPED_ANVILS);
    }

    public static boolean isIronAnvil(BlockState state) {
        return state.is(ModTags.Blocks.IRON_ANVILS);
    }

    public static boolean isMithrilAnvil(BlockState state) {
        return state.is(ModTags.Blocks.MITHRIL_ANVILS);
    }

    public static boolean isAdamantiumAnvil(BlockState state) {
        return state.is(ModTags.Blocks.ADAMANTIUM_ANVILS);
    }
    
    public static int getMaxDurability(BlockState state) {
        AnvilConfig config = ModConfig.get().anvil;
        if (isIronAnvil(state)) {
            return config.iron.maxDurability;
        }
        if (isMithrilAnvil(state)) {
            return config.mithril.maxDurability;
        }
        return Integer.MAX_VALUE;
    }
    
    public static int getInitialDurability(BlockState state) {
        AnvilConfig config = ModConfig.get().anvil;
        if (isIronAnvil(state)) {
            if (isDamaged(state)) {
                return config.iron.damagedThreshold;
            }
            if (isChipped(state)) {
                return config.iron.chippedThreshold;
            }
            return config.iron.maxDurability;
        }
        if (isMithrilAnvil(state)) {
            if (isDamaged(state)) {
                return config.mithril.damagedThreshold;
            }
            if (isChipped(state)) {
                return config.mithril.chippedThreshold;
            }
            return config.mithril.maxDurability;
        }
        return Integer.MAX_VALUE;
    }

    public static int getDurability(ServerLevel level, BlockPos pos, BlockState state) {
        if (isAdamantiumAnvil(state)) {
            return Integer.MAX_VALUE;
        }

        AnvilSavedData data = AnvilSavedData.get(level);
        int durability = data.getDurability(pos);
        if (durability >= 0) {
            return durability;
        }
        
        int initialDurability = getInitialDurability(state);
        data.setDurability(pos, initialDurability);
        return initialDurability;
    }
    
    public static int getBlockDurabilityRepair(BlockState state) {
        AnvilConfig config = ModConfig.get().anvil;
        if (isIronAnvil(state)) {
            return config.iron.blockRepairAmount;
        }
        if (isMithrilAnvil(state)) {
            return config.mithril.blockRepairAmount;
        }
        return 0;
    }
    
    public static Block getAnvilBlock(BlockState state, int durability) {
        AnvilConfig config = ModConfig.get().anvil;
        if (isIronAnvil(state)) {
            if (durability <= config.iron.damagedThreshold) {
                return Blocks.DAMAGED_ANVIL;
            }
            if (durability <= config.iron.chippedThreshold) {
                return Blocks.CHIPPED_ANVIL;
            }
            return Blocks.ANVIL;
        }
        if (isMithrilAnvil(state)) {
            if (durability <= config.mithril.damagedThreshold) {
                return ModBlocks.DAMAGED_MITHRIL_ANVIL;
            }
            if (durability <= config.mithril.chippedThreshold) {
                return ModBlocks.CHIPPED_MITHRIL_ANVIL;
            }
            return ModBlocks.MITHRIL_ANVIL;
        }
        return state.getBlock();
    }
    
    public static Block getNextAnvilStage(BlockState state) {
        if (isIronAnvil(state)) {
            if (state.is(Blocks.ANVIL)) {
                return Blocks.CHIPPED_ANVIL;
            }
            if (isChipped(state)) {
                return Blocks.DAMAGED_ANVIL;
            }
            return null;
        }
        if (isMithrilAnvil(state)) {
            if (state.is(ModBlocks.MITHRIL_ANVIL)) {
                return ModBlocks.CHIPPED_MITHRIL_ANVIL;
            }
            if (state.is(ModBlocks.CHIPPED_MITHRIL_ANVIL)) {
                return ModBlocks.DAMAGED_MITHRIL_ANVIL;
            }
            return null;
        }
        return state.getBlock();
    }

    public static void setDurability(ServerLevel level, BlockPos pos, int durability) {
        AnvilSavedData.get(level).setDurability(pos, durability);
    }

    public static void removeDurability(ServerLevel level, BlockPos pos) {
        AnvilSavedData.get(level).remove(pos);
    }

    public static int consumeUse(ServerLevel level, BlockPos pos, BlockState state) {
        if (isAdamantiumAnvil(state)) {
            level.levelEvent(LevelEvent.SOUND_ANVIL_USED, pos, 0);
            return Integer.MAX_VALUE;
        }

        int current = getDurability(level, pos, state);
        int remaining = current - 1;
        if (remaining <= 0) {
            removeDurability(level, pos);
            level.removeBlock(pos, false);
            level.levelEvent(LevelEvent.SOUND_ANVIL_BROKEN, pos, 0);
            return 0;
        }

        Block block = getAnvilBlock(state, remaining);
        if (state.getBlock() != block) {
            Direction facing = state.getValue(AnvilBlock.FACING);
            level.setBlock(pos, block.defaultBlockState().setValue(AnvilBlock.FACING, facing), Block.UPDATE_ALL);
        }
        setDurability(level, pos, remaining);
        level.levelEvent(LevelEvent.SOUND_ANVIL_USED, pos, 0);
        return remaining;
    }
    
    public static boolean repairWithBlock(ServerLevel level, BlockPos pos, BlockState state) {
        if (!isDamaged(state) && !isChipped(state)) {
            return false;
        }

        int current = getDurability(level, pos, state);
        int repaired = Math.min(current + getBlockDurabilityRepair(state), getMaxDurability(state));
        setDurability(level, pos, repaired);
        
        Block block = getAnvilBlock(state, repaired);
        if (state.getBlock() != block) {
            Direction facing = state.getValue(AnvilBlock.FACING);
            level.setBlock(pos, block.defaultBlockState().setValue(AnvilBlock.FACING, facing), Block.UPDATE_ALL);
        }
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }
}
