package com.moros.client.mixin.screen;

import com.moros.Matamoros;
import com.moros.feature.workstation.crafting.time.CraftingProgressAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends EffectRenderingInventoryScreen<InventoryMenu> {
    @Unique
    private static final ResourceLocation matamoros$CRAFT_PROGRESS_TEXTURE = Matamoros.id("textures/gui/container/inventory_craft_progress.png");

    public InventoryScreenMixin(InventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"))
    private GuiEventListener matamoros$init$addRenderableWidget(InventoryScreen screen, GuiEventListener widget) {
        return widget;
    }

    @Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;addWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"))
    private GuiEventListener matamoros$init$addWidget(InventoryScreen screen, GuiEventListener widget) {
        return widget;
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
        int progressWidth = Math.min(18, Math.round((float) progress * 18.0F / (float) Math.max(1, totalTicks - 1)));
        if (progressWidth > 0) {
            guiGraphics.blit(matamoros$CRAFT_PROGRESS_TEXTURE, this.leftPos + 134, this.topPos + 29, 0, 0, progressWidth, 15, 18, 15);
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    public void matamoros$render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!(this.menu instanceof CraftingProgressAccess access) || !access.matamoros$isRejected()) {
            return;
        }
        Component text = Component.translatable("info.need.crafting_table");
        int textWidth = this.font.width(text);
        int x = this.leftPos + this.imageWidth - 8 - textWidth;
        int y = Math.max(1, this.topPos - 11);
        guiGraphics.drawString(this.font, text, x, y, 0xFFFFFF55);
    }
}
