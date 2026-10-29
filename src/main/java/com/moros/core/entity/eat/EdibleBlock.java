package com.moros.core.entity.eat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public enum EdibleBlock {
    GRASS {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            return state.is(Blocks.GRASS_BLOCK);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
        }
    },
    MYCELIUM {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            return state.is(Blocks.MYCELIUM);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
        }
    },
    SHORT_GRASS {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            return state.is(Blocks.SHORT_GRASS);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            level.destroyBlock(pos, false);
        }
    },
    TALL_GRASS {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            return state.is(Blocks.TALL_GRASS);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            consumeTallPlant(level, pos, state);
        }
    },
    FERN {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            return state.is(Blocks.FERN);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            level.destroyBlock(pos, false);
        }
    },
    LARGE_FERN {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            return state.is(Blocks.LARGE_FERN);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            consumeTallPlant(level, pos, state);
        }
    },
    DEAD_BUSH {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            return state.is(Blocks.DEAD_BUSH);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            level.destroyBlock(pos, false);
        }
    },
    SNOW_LAYER {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            if (!state.is(Blocks.SNOW) || state.getValue(SnowLayerBlock.LAYERS) > 2) {
                return false;
            }
            BlockState belowState = level.getBlockState(pos.below());
            return belowState.is(Blocks.GRASS_BLOCK);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            level.destroyBlock(pos, false);
        }
    },
    BROWN_MUSHROOM {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            return state.is(Blocks.BROWN_MUSHROOM);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            level.destroyBlock(pos, false);
        }
    },
    RED_MUSHROOM {
        @Override
        public boolean matches(Level level, BlockPos pos, BlockState state) {
            return state.is(Blocks.RED_MUSHROOM);
        }

        @Override
        public void consume(Level level, BlockPos pos, BlockState state) {
            level.destroyBlock(pos, false);
        }
    };

    public abstract boolean matches(Level level, BlockPos pos, BlockState state);
    public abstract void consume(Level level, BlockPos pos, BlockState state);

    private static void consumeTallPlant(Level level, BlockPos pos, BlockState state) {
        BlockPos lower = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        BlockPos upper = lower.above();

        if (!level.getBlockState(lower).is(state.getBlock())) {
            level.destroyBlock(pos, false);
            return;
        }

        level.setBlock(upper, Blocks.AIR.defaultBlockState(), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
        level.setBlock(lower, Blocks.AIR.defaultBlockState(), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
    }
}
