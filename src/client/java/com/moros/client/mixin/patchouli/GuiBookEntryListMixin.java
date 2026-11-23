package com.moros.client.mixin.patchouli;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.common.book.Book;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.gui.GuiBookEntryList")
public class GuiBookEntryListMixin {
    @Inject(method = "createSearchBar", at = @At("RETURN"))
    private void matamoros$createSearchBar$modifyPosition(CallbackInfoReturnable<EditBox> cir) {
        EditBox field = cir.getReturnValue();
        field.setX(164);
        field.setY(-7);
    }

    @Redirect(method = "drawForegroundElements", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/gui/GuiBookEntryList;drawFromTexture(Lnet/minecraft/client/gui/GuiGraphics;Lvazkii/patchouli/common/book/Book;IIIIII)V"))
    private void matamoros$drawForegroundElements$redirectSearchTexture(GuiGraphics graphics, Book book, int x, int y, int u, int v, int w, int h) {
        if (u == 140 && v == 183) {
            GuiBook.drawFromTexture(graphics, book, x, y - 2, 140, 210, 109, 16);
        }
        else {
            GuiBook.drawFromTexture(graphics, book, x, y, u, v, w, h);
        }
    }

    @Redirect(method = "drawForegroundElements", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I"))
    private int matamoros$drawForegroundElements$redirectSearchText(GuiGraphics graphics, Font font, Component text, int x, int y, int color, boolean dropShadow) {
        int maxTextWidth = 98 - font.width("_");
        String visibleText = font.plainSubstrByWidth(text.getString(), maxTextWidth, true);
        boolean showCursor = (System.currentTimeMillis() / 300L) % 2 == 0;
        Component toDraw = Component.literal(showCursor ? visibleText + "_" : visibleText).withStyle(text.getStyle());
        return graphics.drawString(font, toDraw, x - 9, y, color, dropShadow);
    }
}
