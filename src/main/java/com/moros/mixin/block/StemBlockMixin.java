package com.moros.mixin.block;

import com.moros.feature.farming.crop.crop.CropGrowthHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StemBlock.class)
public abstract class StemBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void matamoros$onRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!CropGrowthHandler.shouldStemGrow(level, pos, random)) {
            ci.cancel();
        }
    }
}
