package com.moros.client.mixin.player;

import com.moros.config.ModConfig;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @ModifyConstant(method = "hasEnoughFoodToStartSprinting", constant = @Constant(floatValue = 6.0F))
    private float matamoros$hasEnoughFoodToStartSprinting(float constant) {
        return ModConfig.get().player.hunger.minFoodToSprint;
    }
}
