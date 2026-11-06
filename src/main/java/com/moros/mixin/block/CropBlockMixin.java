package com.moros.mixin.block;

import com.moros.agriculture.crop.CropBlightHandler;
import com.moros.agriculture.crop.CropGrowthHandler;
import com.moros.agriculture.crop.CropStateProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CropBlock.class)
public abstract class CropBlockMixin extends Block {
    public CropBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void matamoros$initDefaultState(BlockBehaviour.Properties properties, CallbackInfo ci) {
        if (this.stateDefinition.getProperties().contains(CropStateProperties.BLIGHTED)) {
            this.registerDefaultState(this.defaultBlockState().setValue(CropStateProperties.BLIGHTED, false));
        }
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void matamoros$appendProperties(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(CropStateProperties.BLIGHTED);
    }

    @Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
    private void matamoros$isRandomlyTicking(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (CropBlightHandler.isBlighted(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void matamoros$onRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (CropBlightHandler.handleBlightTick(level, pos, state, random)) {
            ci.cancel();
            return;
        }
        if (!CropGrowthHandler.shouldCropGrow(level, pos, random)) {
            ci.cancel();
        }
    }
}
