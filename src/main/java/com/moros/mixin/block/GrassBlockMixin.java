package com.moros.mixin.block;

import com.moros.config.ModConfig;
import com.moros.world.moon.MoonEventHandler;
import com.moros.world.moon.MoonPhaseType;
import com.moros.world.moon.MoonSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GrassBlock.class)
public abstract class GrassBlockMixin extends Block {
    public GrassBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Animal animal)) {
            return;
        }
        if (level.dimension() != Level.OVERWORLD || !MoonEventHandler.isNight(serverLevel)) {
            return;
        }
        if (MoonSavedData.get(serverLevel).getCurrentPhase() != MoonPhaseType.BLOOD_MOON) {
            return;
        }
        if (animal.getRandom().nextInt(ModConfig.get().moon.blood.witherRoseChance) != 0) {
            return;
        }
        
        BlockPos abovePos = pos.above();
        if (!serverLevel.getBlockState(abovePos).isAir()) {
            return;
        }
        if (!serverLevel.canSeeSky(abovePos)) {
            return;
        }
        
        serverLevel.setBlock(abovePos, Blocks.WITHER_ROSE.defaultBlockState(), Block.UPDATE_ALL);
    }
}
