package com.moros.mixin.item;

import com.moros.feature.farming.crop.crop.CropBlightHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoneMealItem.class)
public abstract class BoneMealItemMixin {
    @Inject(method = "growCrop", at = @At("HEAD"), cancellable = true)
    private static void matamoros$growCrop(ItemStack stack, Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState state = level.getBlockState(pos);
        if (CropBlightHandler.isBlighted(state)) {
            if (!level.isClientSide()) {
                CropBlightHandler.cureCrop(level, pos, state);
                stack.shrink(1);
            }
            cir.setReturnValue(true);
            return;
        }
        if (state.getBlock() instanceof BonemealableBlock block && block.isValidBonemealTarget(level, pos, state)) {
            if (CropBlightHandler.handleBoneMeal(stack, level, pos, state, level.getRandom())) {
                cir.setReturnValue(true);
            }
        }
    }
}
