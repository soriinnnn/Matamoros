package com.moros.client.mixin.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.moros.client.feature.world.portal.PortalOverlayState;
import com.moros.feature.player.attribute.PlayerAttributeHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Shadow @Final
    private Minecraft minecraft;

    @Shadow @Final
    private static ResourceLocation ARMOR_EMPTY_SPRITE;

    @Shadow @Final
    private static ResourceLocation ARMOR_FULL_SPRITE;

    @WrapOperation(method = "renderPortalOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockModelShaper;getParticleIcon(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"))
    private TextureAtlasSprite matamoros$renderPortalOverlay$useActualPortalTexture(BlockModelShaper instance, BlockState defaultPortalState, Operation<TextureAtlasSprite> original) {
        return original.call(instance, PortalOverlayState.resolve(defaultPortalState));
    }

    @ModifyConstant(method = "renderFood", constant = @Constant(intValue = 10))
    private int matamoros$renderFood(int constant) {
        if (this.minecraft.player != null) {
            return (PlayerAttributeHandler.getMaxFoodLevel(this.minecraft.player) + 1) / 2;
        }
        return constant;
    }

    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
    private static void matamoros$renderArmor(GuiGraphics guiGraphics, Player player, int y, int heartRows, int rowHeight, int x, CallbackInfo ci) {
        double armorValue = player.getAttributeValue(Attributes.ARMOR);
        if (armorValue <= 0.0D) {
            ci.cancel();
            return;
        }
        RenderSystem.enableBlend();
        int top = y - (heartRows - 1) * rowHeight - 10;
        for (int i = 0; i < 10; ++i) {
            int left = x + i * 8;
            double iconStart = (double) i * 2.0D;
            double iconEnd = (double) (i + 1) * 2.0D;
            if (armorValue >= iconEnd) {
                guiGraphics.blitSprite(ARMOR_FULL_SPRITE, left, top, 9, 9);
            } 
            else if (armorValue <= iconStart) {
                guiGraphics.blitSprite(ARMOR_EMPTY_SPRITE, left, top, 9, 9);
            } 
            else {
                double fraction = (armorValue - iconStart) / 2.0D;
                int filledWidth = Mth.clamp((int) Math.round(9.0D * fraction), 2, 8);
                guiGraphics.blitSprite(ARMOR_EMPTY_SPRITE, left, top, 9, 9);
                guiGraphics.enableScissor(left, top, left + filledWidth, top + 9);
                guiGraphics.blitSprite(ARMOR_FULL_SPRITE, left, top, 9, 9);
                guiGraphics.disableScissor();
            }
        }
        RenderSystem.disableBlend();
        ci.cancel();
    }
}
