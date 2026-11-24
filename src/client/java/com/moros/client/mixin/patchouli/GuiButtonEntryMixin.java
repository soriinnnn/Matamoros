package com.moros.client.mixin.patchouli;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.BookIcon;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.common.book.Book;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.gui.button.GuiButtonEntry")
public class GuiButtonEntryMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void matamoros$init$adjustHitbox(GuiBook parent, int x, int y, BookEntry entry, Button.OnPress onPress, CallbackInfo ci) {
        AbstractWidget self = (AbstractWidget) (Object) this;
        self.setY(self.getY() - 1);
        self.setHeight(14);
    }

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
    private void matamoros$renderWidget$expandHoverBackground(GuiGraphics graphics, int minX, int minY, int maxX, int maxY, int color) {
        AbstractWidget self = (AbstractWidget) (Object) this;
        if (self.isHovered()) {
            graphics.fill(minX, minY - 1, (self.getX() + self.getWidth()) * 2, maxY - 1, color);
        }
    }

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I"))
    private int matamoros$renderWidget$centerText(GuiGraphics graphics, Font font, Component text, int x, int y, int color, boolean dropShadow) {
        return graphics.drawString(font, text, x, y + 3, color, dropShadow);
    }

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/BookIcon;render(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private void matamoros$renderWidget$centerIcon(BookIcon icon, GuiGraphics graphics, int x, int y) {
        icon.render(graphics, x + 2, y + 3);
    }

    @Redirect(method = "renderWidget", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/gui/GuiBook;drawLock(Lnet/minecraft/client/gui/GuiGraphics;Lvazkii/patchouli/common/book/Book;II)V"))
    private void matamoros$renderWidget$centerLock(GuiGraphics graphics, Book book, int x, int y) {
        GuiBook.drawLock(graphics, book, x + 2, y + 3);
    }
}
