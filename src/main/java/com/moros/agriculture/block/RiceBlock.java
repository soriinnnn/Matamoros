package com.moros.agriculture.block;

import com.mojang.serialization.MapCodec;
import com.moros.agriculture.crop.CropBlightHandler;
import com.moros.agriculture.crop.CropGrowthHandler;
import com.moros.core.item.ModItems;
import com.moros.core.tag.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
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

    @Override @NotNull
    public BlockState getStateForAge(int age) {
        return this.defaultBlockState().setValue(this.getAgeProperty(), age).setValue(WATERLOGGED, true);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModTags.Blocks.RICE_PLANTABLE_ON);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!this.mayPlaceOn(level.getBlockState(pos.below()), level, pos.below())) {
            return false;
        }
        FluidState fluid = level.getFluidState(pos);
        boolean hasWater = state.hasProperty(WATERLOGGED) && state.getValue(WATERLOGGED) || fluid.is(FluidTags.WATER) && fluid.isSource();
        boolean shallowWater = !level.getFluidState(pos.above()).is(FluidTags.WATER);
        return hasWater && shallowWater;
    }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        boolean isWater = fluidState.is(FluidTags.WATER) && fluidState.isSource();
        boolean shallowWater = !context.getLevel().getFluidState(context.getClickedPos().above()).is(FluidTags.WATER);
        return (isWater && shallowWater) ? this.defaultBlockState().setValue(WATERLOGGED, true) : null;
    }

    @Override @NotNull
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
            return state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override @NotNull
    public ItemStack pickupBlock(@Nullable Player player, LevelAccessor level, BlockPos pos, BlockState state) {
        if (state.getValue(WATERLOGGED)) {
            level.destroyBlock(pos, true, player);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            return new ItemStack(Items.WATER_BUCKET);
        }
        return ItemStack.EMPTY;
    }

    @Override @NotNull
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(WATERLOGGED) || !this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
            return;
        }
        if (CropBlightHandler.handleBlightTick(level, pos, state, random)) {
            return;
        }
        if (!CropGrowthHandler.shouldUnderwaterCropGrow(level, pos, random)) {
            return;
        }
        if (level.getRawBrightness(pos, 0) >= 9) {
            int currentAge = this.getAge(state);
            if (currentAge < this.getMaxAge()) {
                float speed = 7.0F;
                if (random.nextInt((int) (25.0F / speed) + 1) == 0) {
                    level.setBlock(pos, this.getStateForAge(currentAge + 1), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED);
    }
}
