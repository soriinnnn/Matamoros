package com.moros.client.mixin.screen;

import com.moros.foundation.network.CycleQualityPayload;
import com.moros.foundation.network.ToggleCraftingPayload;
import com.moros.feature.workstation.crafting.time.CraftingProgressAccess;
import com.moros.feature.equipment.quality.ItemQuality;
import com.moros.mixin.inventory.ResultSlotAccessor;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> {
    @Shadow public abstract T getMenu();

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void matamoros$slotClicked(Slot slot, int slotId, int mouseButton, ClickType type, CallbackInfo ci) {
        if (!(slot instanceof ResultSlot resultSlot)) {
            return;
        }
        if (mouseButton == 1 && type == ClickType.PICKUP) {
            handleQualityCycling(resultSlot, ci);
            return;
        }
        if (mouseButton == 0 && (type == ClickType.PICKUP || type == ClickType.QUICK_MOVE)) {
            handleCraftingToggle(resultSlot, ci);
        }
    }
    
    @Unique
    private void handleQualityCycling(ResultSlot slot, CallbackInfo ci) {
        ci.cancel();
        ItemStack stack = slot.getItem();
        if (stack.isEmpty() || !ItemQuality.isQualifiable(stack)) {
            return;
        }
        CraftingContainer craftSlots = ((ResultSlotAccessor) slot).matamoros$getCraftSlots();
        if (ItemQuality.isRepairCrafting(craftSlots)) {
            return;
        }
        ClientPlayNetworking.send(new CycleQualityPayload(this.getMenu().containerId));
    }
    
    @Unique
    private void handleCraftingToggle(ResultSlot slot, CallbackInfo ci) {
        T menu = this.getMenu();
        if (!(menu instanceof CraftingProgressAccess access)) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null || player.isCreative()) {
            return;
        }
        if (access.matamoros$isCrafting()) {
            ci.cancel();
            ClientPlayNetworking.send(new ToggleCraftingPayload(menu.containerId));
            return;
        }
        ItemStack result = slot.getItem();
        if (!result.isEmpty()) {
            ci.cancel();
            ClientPlayNetworking.send(new ToggleCraftingPayload(menu.containerId));
        }
    }
}
