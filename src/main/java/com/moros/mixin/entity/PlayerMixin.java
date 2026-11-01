package com.moros.mixin.entity;

import com.moros.config.ModConfig;
import com.moros.mining.requirement.ToolRequirementHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void matamoros$getDestroySpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        Player player = (Player) (Object) this;
        if (player.isCreative()) {
            return;
        }
        if (!ToolRequirementHandler.canHarvest(player.getMainHandItem(), state)) {
            float multiplier = ModConfig.get().tools.mining.incorrectHarvestSpeedMultiplier;
            cir.setReturnValue(cir.getReturnValue() * multiplier);
        }
    }

    @Inject(method = "hasCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
    private void matamoros$hasCorrectToolForDrops(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (!ToolRequirementHandler.canHarvest(player.getMainHandItem(), state)) {
            cir.setReturnValue(false);
        }
    }
}
