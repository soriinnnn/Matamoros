package com.moros.mixin.entity.villager;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moros.feature.farming.crop.crop.CropBlightHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.HarvestFarmland;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HarvestFarmland.class)
public abstract class HarvestFarmlandMixin {
    @ModifyReturnValue(method = "validPos", at = @At("RETURN"))
    private boolean matamoros$validPos(boolean original, BlockPos pos, ServerLevel level) {
        return original && !CropBlightHandler.isBlighted(level.getBlockState(pos));
    }
}