package com.moros.client.mixin.patchouli;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.common.book.Book;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.gui.GuiBookLanding")
public class GuiBookLandingMixin {
    @Inject(method = "drawHeader", at = @At("HEAD"), cancellable = true)
    private void matamoros$drawHeader(GuiGraphics graphics, CallbackInfo ci) {
        ci.cancel();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        Book book = ((GuiBook) (Object) this).book;
        GuiBook.drawFromTexture(graphics, book, -8, 12, 0, 180, 140, 31);
        int color = book.nameplateColor;
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, book.getBookItem().getHoverName(), 15, 15, color, false);
        Component subtitle = Component.literal(" ").append(book.getSubtitle().withStyle(book.getFontStyle()));
        graphics.drawString(font, subtitle, 15, 25, color, false);
    }
}
