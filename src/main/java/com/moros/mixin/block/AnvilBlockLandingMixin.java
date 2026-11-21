package com.moros.mixin.block;

import com.moros.feature.workstation.anvil.durability.AnvilDurabilityManager;
import com.moros.feature.workstation.anvil.durability.AnvilFallingEntityAccess;
import com.moros.foundation.registry.ModBlocks;
import com.moros.foundation.tag.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnvilBlock.class)
public abstract class AnvilBlockLandingMixin {
    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private static void matamoros$damage(BlockState state, CallbackInfoReturnable<BlockState> cir) {
        Block block = AnvilDurabilityManager.getNextAnvilStage(state);
        if (block == null) {
            cir.setReturnValue(null);
            return;
        }
        if (block == state.getBlock()) {
            cir.setReturnValue(state);
            return;
        }
        Direction facing = state.getValue(AnvilBlock.FACING);
        cir.setReturnValue(block.defaultBlockState().setValue(AnvilBlock.FACING, facing));
    }

    @Inject(method = "onLand", at = @At("TAIL"))
    private void matamoros$onLand(Level level, BlockPos pos, BlockState fallingState, BlockState currentState, FallingBlockEntity entity, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof AnvilFallingEntityAccess access)) {
            return;
        }

        BlockState placedState = level.getBlockState(pos);
        if (!AnvilDurabilityManager.isAnvil(placedState)) {
            AnvilDurabilityManager.removeDurability(serverLevel, pos);
            return;
        }
        if (AnvilDurabilityManager.isAdamantiumAnvil(placedState)) {
            return;
        }

        int durability = access.matamoros$getAnvilDurability();
        if (durability < 0) {
            durability = AnvilDurabilityManager.getDurability(serverLevel, pos, fallingState);
        }
        durability = Math.min(durability, AnvilDurabilityManager.getInitialDurability(placedState));
        AnvilDurabilityManager.setDurability(serverLevel, pos, durability);
    }
}
