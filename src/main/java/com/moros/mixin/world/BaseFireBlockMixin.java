package com.moros.mixin.world;

import com.moros.feature.world.dimension.portal.VerticalPortalHandler;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BaseFireBlock.class)
public abstract class BaseFireBlockMixin {
    @Inject(method = "inPortalDimension", at = @At("HEAD"), cancellable = true)
    private static void matamoros$inPortalDimension$allowCustomDimensions(Level level, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(VerticalPortalHandler.isValidDimension(level));
    }
}
