package com.moros.mixin.entity.projectile;

import com.moros.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EyeOfEnder.class)
public abstract class EyeOfEnderMixin {
    @Shadow private boolean surviveAfterDeath;

    @Inject(method = "signalTo", at = @At("TAIL"))
    private void matamoros$signalTo$preventShatter(BlockPos pos, CallbackInfo ci) {
        if (ModConfig.get().world.structures.preventEnderEyeShatter) {
            this.surviveAfterDeath = true;
        }
    }
}
