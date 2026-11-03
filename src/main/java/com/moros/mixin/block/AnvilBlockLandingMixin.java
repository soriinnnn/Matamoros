package com.moros.mixin.block;

import com.moros.anvil.durability.AnvilDurabilityManager;
import com.moros.anvil.durability.AnvilFallingEntityAccess;
import com.moros.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilBlock.class)
public abstract class AnvilBlockLandingMixin {
    @Inject(method = "onLand", at = @At("TAIL"))
    private void matamoros$onLand(Level level, BlockPos pos, BlockState fallingState, BlockState currentState, FallingBlockEntity entity, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof AnvilFallingEntityAccess access)) {
            return;
        }

        BlockState placedState = level.getBlockState(pos);
        if (!AnvilDurabilityManager.isAnvil(placedState)) {
            AnvilDurabilityManager.remove(serverLevel, pos);
            return;
        }

        int durability = access.matamoros$getAnvilDurability();
        if (durability < 0) {
            durability = AnvilDurabilityManager.getDurability(serverLevel, pos, fallingState);
        }

        if (placedState.is(Blocks.DAMAGED_ANVIL)) {
            durability = Math.min(durability, ModConfig.get().anvil.damagedThreshold);
        } 
        else if (placedState.is(Blocks.CHIPPED_ANVIL)) {
            durability = Math.min(durability, ModConfig.get().anvil.chippedThreshold);
        }

        AnvilDurabilityManager.setDurability(serverLevel, pos, durability);
    }
}
