package com.moros.client.mixin.patchouli;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.common.book.Book;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.gui.GuiBookEntryList")
public class GuiBookEntryListMixin {
    @Unique
    private static final int MATAMOROS$SPACING = 15;
    @Unique
    private static final int MATAMOROS$ENTRIES_IN_FIRST_PAGE = 8;
    @Unique
    private static final int MATAMOROS$ENTRIES_PER_PAGE = 9;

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

    @ModifyConstant(method = "drawForegroundElements", constant = @Constant(intValue = 13))
    private int matamoros$drawForegroundElements$modifyFillerThreshold(int original) {
        return MATAMOROS$ENTRIES_PER_PAGE;
    }

    @ModifyConstant(method = "addEntryButtons", constant = @Constant(intValue = 11))
    private int matamoros$addEntryButtons$modifySpacing(int original) {
        return MATAMOROS$SPACING;
    }

    @ModifyVariable(method = "buildEntryButtons", at = @At("STORE"), ordinal = 0)
    private int matamoros$buildEntryButtons$modifyFirstPageCount(int count) {
        return count + (11 - MATAMOROS$ENTRIES_IN_FIRST_PAGE);
    }

    @ModifyConstant(method = "buildEntryButtons", constant = @Constant(intValue = 11))
    private int matamoros$buildEntryButtons$modifyFirstPageLimit(int original) {
        return MATAMOROS$ENTRIES_IN_FIRST_PAGE;
    }

    @ModifyConstant(method = "buildEntryButtons", constant = @Constant(intValue = 13))
    private int matamoros$buildEntryButtons$modifyEntriesPerPage(int original) {
        return MATAMOROS$ENTRIES_PER_PAGE;
    }

    @ModifyConstant(method = "buildEntryButtons", constant = @Constant(floatValue = 26.0F))
    private float matamoros$buildEntryButtons$modifyDivisor(float original) {
        return (float) (MATAMOROS$ENTRIES_PER_PAGE * 2);
    }

    @ModifyConstant(method = "buildEntryButtons", constant = @Constant(intValue = 18))
    private int matamoros$buildEntryButtons$modifySubsequentPageTop(int original) {
        return 23;
    }

    @Inject(method = "getEntryCountStart", at = @At("HEAD"), cancellable = true)
    private void matamoros$getEntryCountStart(CallbackInfoReturnable<Integer> cir) {
        GuiBook book = (GuiBook) (Object) this;
        if (book.getSpread() == 0) {
            cir.setReturnValue(0);
        }
        else {
            cir.setReturnValue(MATAMOROS$ENTRIES_IN_FIRST_PAGE + (MATAMOROS$ENTRIES_PER_PAGE * 2) * (book.getSpread() - 1));
        }
    }
}
