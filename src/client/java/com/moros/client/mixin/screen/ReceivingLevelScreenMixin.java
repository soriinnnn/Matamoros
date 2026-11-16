package com.moros.client.mixin.screen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.client.world.portal.ClientPortalOverlayState;
import com.moros.core.network.PlayerReadyPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.state.BlockState;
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

    @WrapOperation(method = "getNetherPortalSprite", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockModelShaper;getParticleIcon(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"))
    private TextureAtlasSprite matamoros$getNetherPortalSprite$useActualPortalTexture(BlockModelShaper instance, BlockState defaultPortalState, Operation<TextureAtlasSprite> original) {
        return original.call(instance, ClientPortalOverlayState.resolve(defaultPortalState));
    }
}
