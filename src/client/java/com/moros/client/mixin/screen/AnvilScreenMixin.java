package com.moros.client.mixin.screen;

import com.moros.anvil.tier.AnvilTierAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> {
    public AnvilScreenMixin(AnvilMenu menu, Inventory inventory, Component title, ResourceLocation texture) {
        super(menu, inventory, title, texture);
    }

    @ModifyConstant(method = "renderLabels", constant = @Constant(intValue = 40))
    private int matamoros$removeTooExpensiveLimit(int constant) {
        return Integer.MAX_VALUE;
    }

    @ModifyArg(method = "renderLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"), index = 0)
    private String matamoros$modifyCostTranslationKey(String key) {
        if ("container.repair.cost".equals(key)) {
            return "container.repair.cost.points";
        }
        return key;
    }

    @Inject(method = "renderLabels", at = @At("TAIL"))
    protected void matamoros$renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.menu instanceof AnvilTierAccess access && access.matamoros$isItemRejected()) {
            Component text = Component.translatable("info.need.advance.anvil");
            int textWidth = this.font.width(text);
            int x = this.imageWidth - 8 - textWidth;
            int y = (this.topPos - 11 < 1) ? (1 - this.topPos) : -11;
            guiGraphics.drawString(this.font, text, x, y, 16777045);
        }
    }
}
