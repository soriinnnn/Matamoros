package com.moros.client.mixin.screen;

import com.moros.feature.workstation.furnace.heat.FurnaceRejectionReason;
import com.moros.feature.workstation.furnace.tier.FurnaceTierAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.FurnaceScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceScreen.class)
public abstract class AbstractFurnaceScreenMixin extends AbstractContainerScreen<AbstractFurnaceMenu> {
    @Unique
    private static final ResourceLocation matamoros$BRICK_TEXTURE = ResourceLocation.fromNamespaceAndPath("matamoros", "textures/gui/container/brick_furnace.png");
    @Unique
    private static final ResourceLocation matamoros$DEEPSLATE_TEXTURE = ResourceLocation.fromNamespaceAndPath("matamoros", "textures/gui/container/deepslate_furnace.png");
    @Unique
    private static final ResourceLocation matamoros$NETHERRACK_TEXTURE = ResourceLocation.fromNamespaceAndPath("matamoros", "textures/gui/container/netherrack_furnace.png");

    @Unique
    private static final ResourceLocation matamoros$BRICK_LIT_PROGRESS_SPRITE = ResourceLocation.fromNamespaceAndPath("matamoros", "container/brick_furnace/lit_progress");
    @Unique
    private static final ResourceLocation matamoros$DEEPSLATE_LIT_PROGRESS_SPRITE = ResourceLocation.fromNamespaceAndPath("matamoros", "container/deepslate_furnace/lit_progress");
    @Unique
    private static final ResourceLocation matamoros$NETHERRACK_LIT_PROGRESS_SPRITE = ResourceLocation.fromNamespaceAndPath("matamoros", "container/netherrack_furnace/lit_progress");

    @Unique
    private static final ResourceLocation matamoros$BRICK_BURN_PROGRESS_SPRITE = ResourceLocation.fromNamespaceAndPath("matamoros", "container/brick_furnace/burn_progress");
    @Unique
    private static final ResourceLocation matamoros$DEEPSLATE_BURN_PROGRESS_SPRITE = ResourceLocation.fromNamespaceAndPath("matamoros", "container/deepslate_furnace/burn_progress");
    @Unique
    private static final ResourceLocation matamoros$NETHERRACK_BURN_PROGRESS_SPRITE = ResourceLocation.fromNamespaceAndPath("matamoros", "container/netherrack_furnace/burn_progress");

    public AbstractFurnaceScreenMixin(AbstractFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractFurnaceScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"))
    private GuiEventListener matamoros$init(AbstractFurnaceScreen screen, GuiEventListener widget) {
        return widget;
    }

    @ModifyArg(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"), index = 0)
    private ResourceLocation matamoros$getContainerTexture(ResourceLocation original) {
        if ((Object) this instanceof FurnaceScreen && this.menu instanceof FurnaceTierAccess access) {
            return switch (access.matamoros$getFurnaceTier()) {
                case BRICK -> matamoros$BRICK_TEXTURE;
                case DEEPSLATE -> matamoros$DEEPSLATE_TEXTURE;
                case NETHERRACK -> matamoros$NETHERRACK_TEXTURE;
                case STONE -> original;
            };
        }
        return original;
    }

    @ModifyArg(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V", ordinal = 0), index = 0)
    private ResourceLocation matamoros$getLitProgressSprite(ResourceLocation original) {
        if ((Object) this instanceof FurnaceScreen && this.menu instanceof FurnaceTierAccess access) {
            return switch (access.matamoros$getFurnaceTier()) {
                case BRICK -> matamoros$BRICK_LIT_PROGRESS_SPRITE;
                case DEEPSLATE -> matamoros$DEEPSLATE_LIT_PROGRESS_SPRITE;
                case NETHERRACK -> matamoros$NETHERRACK_LIT_PROGRESS_SPRITE;
                case STONE -> original;
            };
        }
        return original;
    }

    @ModifyArg(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V", ordinal = 1), index = 0)
    private ResourceLocation matamoros$getBurnProgressSprite(ResourceLocation original) {
        if ((Object) this instanceof FurnaceScreen && this.menu instanceof FurnaceTierAccess access) {
            return switch (access.matamoros$getFurnaceTier()) {
                case BRICK -> matamoros$BRICK_BURN_PROGRESS_SPRITE;
                case DEEPSLATE -> matamoros$DEEPSLATE_BURN_PROGRESS_SPRITE;
                case NETHERRACK -> matamoros$NETHERRACK_BURN_PROGRESS_SPRITE;
                case STONE -> original;
            };
        }
        return original;
    }

    @Inject(method = "render", at = @At("TAIL"))
    public void matamoros$renderRejection(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!(this.menu instanceof FurnaceTierAccess access)) {
            return;
        }
        FurnaceRejectionReason reason = access.matamoros$getRejectionReason();
        if (reason == FurnaceRejectionReason.NONE) {
            return;
        }
        Component text = reason.getMessage();
        int textWidth = this.font.width(text);
        int x = this.leftPos + this.imageWidth - 8 - textWidth;
        int y = Math.max(1, this.topPos - 11);
        guiGraphics.drawString(this.font, text, x, y, 0xFFFFFF55);
    }
}
