package com.moros.mixin.attribute;

import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RangedAttribute.class)
public abstract class RangedAttributeMixin {
    @Mutable @Shadow @Final
    private double maxValue;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void matamoros$expandArmorMax(String descriptionId, double def, double min, double max, CallbackInfo ci) {
        if ("attribute.name.generic.armor".equals(descriptionId)) {
            this.maxValue = 100.0D;
        }
    }
}
