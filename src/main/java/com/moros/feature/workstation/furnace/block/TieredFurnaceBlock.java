package com.moros.feature.workstation.furnace.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.moros.foundation.registry.ModBlockEntities;
import com.moros.feature.workstation.furnace.block.entity.TieredFurnaceBlockEntity;
import com.moros.feature.workstation.furnace.tier.FurnaceTier;
import com.moros.feature.workstation.furnace.tier.TieredFurnace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TieredFurnaceBlock extends AbstractFurnaceBlock implements TieredFurnace {
    private static final double CRACKLE_SOUND_CHANCE = 0.1D;
    private static final double FRONT_FACE_OFFSET = 0.52D;
    private static final double SIDE_SPREAD = 0.6D;
    private static final double SIDE_HALF_SPREAD = SIDE_SPREAD / 2.0D;
    private static final double MAX_PARTICLE_HEIGHT = 6.0D / 16.0D;

    public static final MapCodec<TieredFurnaceBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(Codec.STRING.xmap(FurnaceTier::valueOf, FurnaceTier::name).fieldOf("tier").forGetter(TieredFurnaceBlock::getTier), propertiesCodec()).apply(instance, (tier, properties) -> new TieredFurnaceBlock(properties, tier))
    );

    private final FurnaceTier tier;

    public TieredFurnaceBlock(BlockBehaviour.Properties properties, FurnaceTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public FurnaceTier getTier() {
        return tier;
    }

    @SuppressWarnings("unchecked") @Override @NotNull
    protected MapCodec<? extends AbstractFurnaceBlock> codec() {
        return (MapCodec<? extends AbstractFurnaceBlock>) (MapCodec<?>) CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TieredFurnaceBlockEntity(pos, state, tier);
    }

    @Override @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createFurnaceTicker(level, blockEntityType, ModBlockEntities.TIERED_FURNACE);
    }

    @Override
    protected void openContainer(Level level, BlockPos pos, Player player) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TieredFurnaceBlockEntity tieredFurnace) {
            player.openMenu(tieredFurnace);
            player.awardStat(Stats.INTERACT_WITH_FURNACE);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        
        Vec3 centerPos = pos.getBottomCenter();
        if (random.nextDouble() < CRACKLE_SOUND_CHANCE) {
            level.playLocalSound(centerPos.x, centerPos.y, centerPos.z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
        
        Direction direction = state.getValue(FACING);
        Direction.Axis axis = direction.getAxis();
        
        double offset = random.nextDouble() * SIDE_SPREAD - SIDE_HALF_SPREAD;
        double dx = axis == Direction.Axis.X ? direction.getStepX() * FRONT_FACE_OFFSET : offset;
        double dy = random.nextDouble() * MAX_PARTICLE_HEIGHT;
        double dz = axis == Direction.Axis.Z ? direction.getStepZ() * FRONT_FACE_OFFSET : offset;
        
        double x = centerPos.x + dx;
        double y = centerPos.y + dy;
        double z = centerPos.z + dz;
        ParticleOptions flame = (tier != FurnaceTier.NETHERRACK) ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME;
        
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
        level.addParticle(flame, x, y, z, 0.0, 0.0, 0.0);
    }
}
