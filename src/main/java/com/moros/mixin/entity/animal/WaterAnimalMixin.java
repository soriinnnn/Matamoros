package com.moros.mixin.entity.animal;

import net.minecraft.world.entity.animal.WaterAnimal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WaterAnimal.class)
public abstract class WaterAnimalMixin {
    @Inject(method = "getBaseExperienceReward", at = @At("HEAD"), cancellable = true)
    private void matamoros$getBaseExperienceReward(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }
}
