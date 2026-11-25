package com.moros.client.mixin.patchouli;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.patchouli.client.book.gui.GuiBookEntry;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.page.abstr.PageSimpleProcessingRecipe")
public class PageSimpleProcessingRecipeMixin {
	@WrapOperation(method = "drawRecipe(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/crafting/Recipe;IIIIZ)V", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/gui/GuiBookEntry;drawCenteredStringNoShadow(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/util/FormattedCharSequence;III)V"))
	private void matamoros$drawRecipe$suppressTitle(GuiBookEntry instance, GuiGraphics graphics, FormattedCharSequence s, int x, int y, int color, Operation<Void> original) {}

	@Inject(method = "getRecipeHeight", at = @At("RETURN"), cancellable = true)
	private void matamoros$getRecipeHeight$compact(CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(36);
	}
}
