package com.moros.client.mixin.patchouli;

import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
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
    @Shadow
    private EditBox searchField;
    @Unique
    private static final int MATAMOROS$SPACING = 15;
    @Unique
    private static final int MATAMOROS$ENTRIES_IN_FIRST_PAGE = 8;
    @Unique
    private static final int MATAMOROS$ENTRIES_PER_PAGE = 9;
    @Unique
    private static final int MATAMOROS$HIGHLIGHT_COLOR = 0xFF0000FF;
    @Unique
    private static final int MATAMOROS$CURSOR_COLOR = 0xFF000000;

    @Inject(method = "createSearchBar", at = @At("RETURN"))
    private void matamoros$createSearchBar$modifyPosition(CallbackInfoReturnable<EditBox> cir) {
        EditBox field = cir.getReturnValue();
        field.setX(164);
        field.setY(-6);
        field.setWidth(90);
    }

    @Redirect(method = "drawForegroundElements", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/gui/GuiBookEntryList;drawFromTexture(Lnet/minecraft/client/gui/GuiGraphics;Lvazkii/patchouli/common/book/Book;IIIIII)V"))
    private void matamoros$drawForegroundElements$redirectSearchTexture(GuiGraphics graphics, Book book, int x, int y, int u, int v, int w, int h) {
        if (u == 140 && v == 183) {
            GuiBook.drawFromTexture(graphics, book, x + 1, y - 3, 140, 210, 108, 16);
        }
        else {
            GuiBook.drawFromTexture(graphics, book, x, y, u, v, w, h);
        }
    }

    @Redirect(method = "drawForegroundElements", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I"))
    private int matamoros$drawForegroundElements$redirectSearchText(GuiGraphics graphics, Font font, Component text, int x, int y, int color, boolean dropShadow) {
        int textX = this.searchField.getX();
        int textY = this.searchField.getY();
        
        int cursorPos = this.searchField.getCursorPosition();
        int highlightPos = ((EditBoxAccessor) this.searchField).matamoros$getHighlightPos();
        int displayPos = ((EditBoxAccessor) this.searchField).matamoros$getDisplayPos();
        
        String fullText = this.searchField.getValue();
        String visibleText = font.plainSubstrByWidth(fullText.substring(displayPos), this.searchField.getInnerWidth());
        
        int cursorOffset = cursorPos - displayPos;
        int highlightOffset = highlightPos - displayPos;
        int result = graphics.drawString(font, Component.literal(visibleText).withStyle(text.getStyle()), textX, textY, color, false);
        
        if (cursorOffset != highlightOffset) {
            matamoros$renderTextHighlight(graphics, font, visibleText, textX, textY, cursorOffset, highlightOffset);
        }
        else {
            matamoros$renderTextCursor(graphics, font, fullText, visibleText, text.getStyle(), color, textX, textY, cursorPos, cursorOffset);
        }
        return result;
    }
    
    @Unique 
    private void matamoros$renderTextHighlight(GuiGraphics graphics, Font font, String text, int x, int y, int cursorOffset, int highlightOffset) {
        int selStart = Mth.clamp(Math.min(cursorOffset, highlightOffset), 0, text.length());
        int selEnd = Mth.clamp(Math.max(cursorOffset, highlightOffset), 0, text.length());
        if (selStart == selEnd) {
            return;
        }
        int selX1 = x + font.width(text.substring(0, selStart));
        int selX2 = x + font.width(text.substring(0, selEnd));
        graphics.fill(RenderType.guiTextHighlight(), selX1, y - 1, selX2, y + 9, MATAMOROS$HIGHLIGHT_COLOR);
    }
    
    @Unique
    private void matamoros$renderTextCursor(GuiGraphics graphics, Font font, String fullText, String visibleText, Style textStyle, int textColor, int x, int y, int cursorPos, int cursorOffset) {
        boolean showCursor = (Util.getMillis() / 300L) % 2L == 0L;
        if (!showCursor || cursorOffset < 0 || cursorOffset > visibleText.length()) {
            return;
        }
        int cursorX = x + font.width(visibleText.substring(0, cursorOffset));
        if (cursorPos >= fullText.length()) {
            graphics.drawString(font, Component.literal("_").withStyle(textStyle), cursorX, y, textColor, false);
        }
        else {
            graphics.fill(cursorX, y - 1, cursorX + 1, y + 9, textColor | MATAMOROS$CURSOR_COLOR);
        }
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
