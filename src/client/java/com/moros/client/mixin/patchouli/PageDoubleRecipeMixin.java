package com.moros.client.mixin.patchouli;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.patchouli.client.book.BookContentsBuilder;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.page.PageCrafting;
import vazkii.patchouli.client.book.page.abstr.PageSimpleProcessingRecipe;
import vazkii.patchouli.client.book.page.abstr.PageWithText;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.page.abstr.PageDoubleRecipe")
public abstract class PageDoubleRecipeMixin<T> extends PageWithText {
	@Shadow
	protected transient T recipe1;
	@Shadow
	protected transient T recipe2;
	@Shadow
	protected transient Component title2;
	@Unique
	private transient T matamoros$recipe3;
	@Unique
	private transient T matamoros$recipe4;

	@Shadow
	protected abstract int getX();

	@Shadow
	protected abstract int getY();

	@Shadow
	protected abstract int getRecipeHeight();

	@Shadow
	protected abstract void drawRecipe(GuiGraphics graphics, T recipe, int recipeX, int recipeY, int mouseX, int mouseY, boolean second);

	@Shadow
	protected abstract T loadRecipe(Level level, BookContentsBuilder builder, BookEntry entry, ResourceLocation loc, boolean linkRecipe);

	@Inject(method = "build", at = @At("TAIL"))
	private void matamoros$build$loadExtraRecipes(Level level, BookEntry entry, BookContentsBuilder builder, int pageNum, CallbackInfo ci) {
		if ((Object) this instanceof PageCrafting) {
			this.title2 = Component.literal("-");
			return;
		}
		if (!((Object) this instanceof PageSimpleProcessingRecipe<?>)) {
			return;
		}
		this.matamoros$recipe3 = this.matamoros$loadExtraRecipe(level, builder, entry, "recipe3", "link_recipe3");
		this.matamoros$recipe4 = this.matamoros$loadExtraRecipe(level, builder, entry, "recipe4", "link_recipe4");
		List<T> recipes = new ArrayList<>(4);
		if (this.recipe1 != null) {
			recipes.add(this.recipe1);
		}
		if (this.recipe2 != null) {
			recipes.add(this.recipe2);
		}
		if (this.matamoros$recipe3 != null) {
			recipes.add(this.matamoros$recipe3);
		}
		if (this.matamoros$recipe4 != null) {
			recipes.add(this.matamoros$recipe4);
		}
		this.recipe1 = recipes.size() > 0 ? recipes.get(0) : null;
		this.recipe2 = recipes.size() > 1 ? recipes.get(1) : null;
		this.matamoros$recipe3 = recipes.size() > 2 ? recipes.get(2) : null;
		this.matamoros$recipe4 = recipes.size() > 3 ? recipes.get(3) : null;
		this.title2 = Component.literal("-");
	}

	@Inject(method = "render", at = @At(value = "INVOKE", target = "Lvazkii/patchouli/client/book/page/abstr/PageWithText;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
	private void matamoros$render$drawExtraRecipes(GuiGraphics graphics, int mouseX, int mouseY, float pticks, CallbackInfo ci) {
		if (!((Object) this instanceof PageSimpleProcessingRecipe<?>) || this.recipe1 == null) {
			return;
		}
		int recipeX = this.getX();
		int recipeY = this.getY();
		int spacing = this.getRecipeHeight();
		if (this.matamoros$recipe3 != null) {
			this.drawRecipe(graphics, this.matamoros$recipe3, recipeX, recipeY + spacing * 2, mouseX, mouseY, true);
		}
		if (this.matamoros$recipe4 != null) {
			this.drawRecipe(graphics, this.matamoros$recipe4, recipeX, recipeY + spacing * 3, mouseX, mouseY, true);
		}
	}

	@Inject(method = "getTextHeight", at = @At("RETURN"), cancellable = true)
	private void matamoros$getTextHeight$adjustForProcessing(CallbackInfoReturnable<Integer> cir) {
		if (!((Object) this instanceof PageSimpleProcessingRecipe<?>) || this.recipe1 == null) {
			return;
		}
		int count = 1;
		if (this.recipe2 != null) {
			count++;
		}
		if (this.matamoros$recipe3 != null) {
			count++;
		}
		if (this.matamoros$recipe4 != null) {
			count++;
		}
		cir.setReturnValue(this.getY() + (count - 1) * this.getRecipeHeight() + 32);
	}

	@Unique
	private T matamoros$loadExtraRecipe(Level level, BookContentsBuilder builder, BookEntry entry, String recipeKey, String linkKey) {
		if (this.sourceObject == null || !this.sourceObject.has(recipeKey)) {
			return null;
		}
		JsonElement element = this.sourceObject.get(recipeKey);
		if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
			return null;
		}
		ResourceLocation id = ResourceLocation.tryParse(element.getAsString());
		if (id == null) {
			return null;
		}
		boolean link = true;
		if (this.sourceObject.has(linkKey)) {
			JsonElement linkElement = this.sourceObject.get(linkKey);
			if (linkElement.isJsonPrimitive() && linkElement.getAsJsonPrimitive().isBoolean()) {
				link = linkElement.getAsBoolean();
			}
		}
		return this.loadRecipe(level, builder, entry, id, link);
	}
}
