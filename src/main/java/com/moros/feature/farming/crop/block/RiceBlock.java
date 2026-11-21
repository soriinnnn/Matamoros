package com.moros.feature.farming.crop.block;

import com.mojang.serialization.MapCodec;
import com.moros.feature.farming.crop.crop.CropBlightHandler;
import com.moros.feature.farming.crop.crop.CropGrowthHandler;
import com.moros.foundation.registry.ModItems;
import com.moros.foundation.tag.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RiceBlock extends CropBlock implements SimpleWaterloggedBlock {
    private static final int GROWTH_CHANCE = 4;

    public static final MapCodec<RiceBlock> CODEC = simpleCodec(RiceBlock::new);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
        Block.box(0.0D, 0.0D, 0.0D, 16.0D, 9.0D, 16.0D),
        Block.box(0.0D, 0.0D, 0.0D, 16.0D, 9.0D, 16.0D),
        Block.box(0.0D, 0.0D, 0.0D, 16.0D, 12.0D, 16.0D),
        Block.box(0.0D, 0.0D, 0.0D, 16.0D, 12.0D, 16.0D),
        Block.box(0.0D, 0.0D, 0.0D, 16.0D, 13.0D, 16.0D),
        Block.box(0.0D, 0.0D, 0.0D, 16.0D, 13.0D, 16.0D),
        Block.box(0.0D, 0.0D, 0.0D, 16.0D, 13.0D, 16.0D),
        Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D)
    };

    public RiceBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(WATERLOGGED, true));
    }

    @Override @NotNull
    public MapCodec<RiceBlock> codec() {
        return CODEC;
    }

    @Override @NotNull
    protected ItemLike getBaseSeedId() {
        return ModItems.RICE;
    }

    @Override @NotNull
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_AGE[this.getAge(state)];
    }
    
    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModTags.Blocks.RICE_PLANTABLE_ON);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return state.getValue(WATERLOGGED) && !level.getFluidState(pos.above()).is(FluidTags.WATER) && this.mayPlaceOn(level.getBlockState(pos.below()), level, pos.below());
    }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return isShallowWaterSource(context.getLevel(), context.getClickedPos()) ? this.defaultBlockState().setValue(WATERLOGGED, true) : null;
    }

    @Override @NotNull
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        level.scheduleTick(pos, this, 1);
        return state;
    }

    @Override @NotNull
    public ItemStack pickupBlock(@Nullable Player player, LevelAccessor level, BlockPos pos, BlockState state) {
        if (!state.getValue(WATERLOGGED)) {
            return ItemStack.EMPTY;
        }
        level.setBlock(pos, state.setValue(WATERLOGGED, false), Block.UPDATE_ALL);
        level.scheduleTick(pos, this, 1);
        return new ItemStack(Items.WATER_BUCKET);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(WATERLOGGED) && !this.isMaxAge(state);
    }

    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int age = Math.min(this.getMaxAge(), this.getAge(state) + this.getBonemealAgeIncrease(level));
        level.setBlock(pos, state.setValue(this.getAgeProperty(), age), Block.UPDATE_CLIENTS);
    }

    @Override @NotNull
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
            return;
        }
        if (CropBlightHandler.handleBlightTick(level, pos, state, random) || !CropGrowthHandler.shouldUnderwaterCropGrow(level, pos, random)) {
            return;
        }
        if (level.getRawBrightness(pos, 0) < 9) {
            return;
        }
        int currentAge = this.getAge(state);
        if (currentAge >= this.getMaxAge()) {
            return;
        }
        if (random.nextInt(GROWTH_CHANCE) == 0) {
            level.setBlock(pos, state.setValue(this.getAgeProperty(), currentAge + 1), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED);
    }

    private static boolean isShallowWaterSource(LevelReader level, BlockPos pos) {
        FluidState fluid = level.getFluidState(pos);
        return fluid.is(FluidTags.WATER) && fluid.isSource() && !level.getFluidState(pos.above()).is(FluidTags.WATER);
    }
}
