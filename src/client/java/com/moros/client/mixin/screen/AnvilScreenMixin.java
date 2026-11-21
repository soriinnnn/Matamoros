package com.moros.client.mixin.screen;

import com.moros.feature.workstation.anvil.tier.AnvilTier;
import com.moros.feature.workstation.anvil.tier.AnvilTierAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> {
    @Shadow
    private EditBox name;

    @Unique
    private static final ResourceLocation matamoros$IRON_TEXTURE = ResourceLocation.withDefaultNamespace("textures/gui/container/anvil.png");
    @Unique
    private static final ResourceLocation matamoros$MITHRIL_TEXTURE = ResourceLocation.fromNamespaceAndPath("matamoros", "textures/gui/container/mithril_anvil.png");
    @Unique
    private static final ResourceLocation matamoros$ADAMANTIUM_TEXTURE = ResourceLocation.fromNamespaceAndPath("matamoros", "textures/gui/container/adamantium_anvil.png");

    public AnvilScreenMixin(AnvilMenu menu, Inventory inventory, Component title, ResourceLocation texture) {
        super(menu, inventory, title, texture);
    }

    @Unique
    private ResourceLocation matamoros$getContainerTexture() {
        if (this.menu instanceof AnvilTierAccess access) {
            AnvilTier tier = access.matamoros$getAnvilTier();
            if (tier == AnvilTier.MITHRIL) {
                return matamoros$MITHRIL_TEXTURE;
            }
            if (tier == AnvilTier.ADAMANTIUM) {
                return matamoros$ADAMANTIUM_TEXTURE;
            }
        }
        return matamoros$IRON_TEXTURE;
    }

    @Redirect(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/ItemCombinerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V"))
    private void matamoros$redirectSuperRenderBg(ItemCombinerScreen<?> screen, GuiGraphics guiGraphics, float f, int i, int j) {
        guiGraphics.blit(matamoros$getContainerTexture(), this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        this.renderErrorIcon(guiGraphics, this.leftPos, this.topPos);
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

    @Inject(method = "subInit", at = @At("RETURN"))
    private void matamoros$restoreItemName(CallbackInfo ci) {
        Slot slot = this.menu.getSlot(0);
        if (slot == null || !slot.hasItem()) {
            return;
        }
        ItemStack stack = slot.getItem();
        if (this.name != null && this.name.getValue().isEmpty()) {
            this.name.setValue(stack.getHoverName().getString());
            this.name.setEditable(true);
        }
    }

    @Inject(method = "renderFg", at = @At("TAIL"))
    protected void matamoros$renderRejection(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!(this.menu instanceof AnvilTierAccess access) || !access.matamoros$isItemRejected()) {
            return;
        }
        Component text = Component.translatable("info.need.advance.anvil");
        int textWidth = this.font.width(text);
        int x = this.leftPos + this.imageWidth - 8 - textWidth;
        int y = Math.max(1, this.topPos - 11);
        graphics.drawString(this.font, text, x, y, 0xFFFFFF55);
    }
}
