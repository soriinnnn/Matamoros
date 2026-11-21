package com.moros.client.mixin.screen;

import com.moros.feature.workstation.grindstone.GrindstoneMenuExtension;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.GrindstoneMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GrindstoneScreen.class)
public abstract class GrindstoneScreenMixin extends AbstractContainerScreen<GrindstoneMenu> {
    @Unique
    private static final int RESULT_SLOT = 2;
    @Unique
    private static final int XP_BACKGROUND_COLOR = 0x4F000000;
    @Unique
    private static final int XP_TEXT_COLOR = 0x80FF20;

    public GrindstoneScreenMixin(GrindstoneMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/GrindstoneScreen;renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private void matamoros$render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!(this.menu instanceof GrindstoneMenuExtension extension)) {
            return;
        }
        int reward = extension.matamoros$getXpReward();
        if (reward <= 0 || !this.menu.getSlot(RESULT_SLOT).hasItem()) {
            return;
        }
        Component text = Component.translatable("container.matamoros.grindstone.xp", reward);
        int textWidth = this.font.width(text);
        int x = this.leftPos + this.imageWidth - 8 - textWidth - 2;
        int y = this.topPos + 69;
        guiGraphics.fill(x - 2, this.topPos + 67, this.leftPos + this.imageWidth - 8, this.topPos + 79, XP_BACKGROUND_COLOR);
        guiGraphics.drawString(this.font, text, x, y, XP_TEXT_COLOR);
    }
}
