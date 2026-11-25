package com.moros.client.mixin.patchouli;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.patchouli.client.book.BookContents;
import vazkii.patchouli.client.book.BookEntry;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.gui.GuiBook")
public class GuiBookMixin {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void matamoros$keyPressed$disableTab(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (keyCode == GLFW.GLFW_KEY_TAB) {
            cir.setReturnValue(true);
        }
    }

    @WrapOperation(method = "drawTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/BookContents;getEntryForStack(Lnet/minecraft/world/item/ItemStack;)Lcom/mojang/datafixers/util/Pair;"))
    private Pair<BookEntry, Integer> matamoros$drawTooltip$disableRecipeLink(BookContents instance, ItemStack stack, Operation<Pair<BookEntry, Integer>> original) {
        return null;
    }
}
