package com.moros.client.mixin.screen;

import com.moros.Matamoros;
import com.moros.feature.workstation.crafting.time.CraftingProgressAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingScreen.class)
public abstract class CraftingScreenMixin extends AbstractContainerScreen<CraftingMenu> {
    @Unique
    private static final ResourceLocation matamoros$CRAFT_PROGRESS_TEXTURE = Matamoros.id("textures/gui/container/craft_progress.png");
    @Unique
    private static final ResourceLocation matamoros$FLINT_TEXTURE = Matamoros.id("textures/gui/container/flint_crafting_table.png");
    @Unique
    private static final ResourceLocation matamoros$COPPER_TEXTURE = Matamoros.id("textures/gui/container/copper_crafting_table.png");
    @Unique
    private static final ResourceLocation matamoros$SILVER_TEXTURE = Matamoros.id("textures/gui/container/silver_crafting_table.png");
    @Unique
    private static final ResourceLocation matamoros$MITHRIL_TEXTURE = Matamoros.id("textures/gui/container/mithril_crafting_table.png");
    @Unique
    private static final ResourceLocation matamoros$ADAMANTIUM_TEXTURE = Matamoros.id("textures/gui/container/adamantium_crafting_table.png");

    public CraftingScreenMixin(CraftingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CraftingScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"))
    private GuiEventListener matamoros$init$addRenderableWidget(CraftingScreen screen, GuiEventListener widget) {
        return widget;
    }

    @Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CraftingScreen;addWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"))
    private GuiEventListener matamoros$init$addWidget(CraftingScreen screen, GuiEventListener widget) {
        return widget;
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void matamoros$alignTitle(CallbackInfo ci) {
        this.titleLabelX = 8;
    }

    @ModifyArg(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"), index = 0)
    private ResourceLocation matamoros$modifyBgTexture(ResourceLocation original) {
        if (!(this.menu instanceof CraftingProgressAccess access)) {
            return original;
        }
        return switch (access.matamoros$getCraftingTier()) {
            case FLINT -> matamoros$FLINT_TEXTURE;
            case COPPER -> matamoros$COPPER_TEXTURE;
            case SILVER -> matamoros$SILVER_TEXTURE;
            case MITHRIL -> matamoros$MITHRIL_TEXTURE;
            case ADAMANTIUM -> matamoros$ADAMANTIUM_TEXTURE;
            default -> original;
        };
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void matamoros$renderBg(GuiGraphics guiGraphics, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        if (!(this.menu instanceof CraftingProgressAccess access)) {
            return;
        }
        int totalTicks = access.matamoros$getTotalCraftTicks();
        int progress = access.matamoros$getCraftProgress();
        if (totalTicks <= 0 || progress <= 0) {
            return;
        }
        int progressWidth = Math.min(24, Math.round((float) progress * 24.0F / (float) Math.max(1, totalTicks - 1)));
        if (progressWidth > 0) {
            guiGraphics.blit(matamoros$CRAFT_PROGRESS_TEXTURE, this.leftPos + 89, this.topPos + 35, 0, 0, progressWidth, 17, 24, 17);
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    public void matamoros$render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!(this.menu instanceof CraftingProgressAccess access) || !access.matamoros$isRejected()) {
            return;
        }
        Component text = Component.translatable("info.need.advance.crafting");
        int textWidth = this.font.width(text);
        int x = this.leftPos + this.imageWidth - 8 - textWidth;
        int y = Math.max(1, this.topPos - 11);
        guiGraphics.drawString(this.font, text, x, y, 0xFFFFFF55);
    }
}
