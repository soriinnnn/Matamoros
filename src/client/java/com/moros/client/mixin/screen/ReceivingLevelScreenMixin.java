package com.moros.client.mixin.screen;

import com.moros.core.network.PlayerReadyPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReceivingLevelScreen.class)
public abstract class ReceivingLevelScreenMixin {
    @Inject(method = "onClose", at = @At("HEAD"))
    private void matamoros$onClose(CallbackInfo ci) {
        if (ClientPlayNetworking.canSend(PlayerReadyPayload.TYPE)) {
            ClientPlayNetworking.send(new PlayerReadyPayload());
        }
    }
}
