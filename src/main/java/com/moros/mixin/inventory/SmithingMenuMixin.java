package com.moros.mixin.inventory;

import com.moros.feature.equipment.item.filter.ModItemFilter;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin extends ItemCombinerMenu {
    public SmithingMenuMixin(MenuType<?> menuType, int i, Inventory inventory, ContainerLevelAccess containerLevelAccess) {
        super(menuType, i, inventory, containerLevelAccess);
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void matamoros$createResult$inputs(CallbackInfo ci) {
        for (int i = 0; i < this.inputSlots.getContainerSize(); i++) {
            if (ModItemFilter.isDisabled(this.inputSlots.getItem(i))) {
                this.resultSlots.setItem(0, ItemStack.EMPTY);
                ci.cancel();
                return;
            }
        }
    }

    @Inject(method = "createResult", at = @At("RETURN"))
    private void matamoros$createResult$result(CallbackInfo ci) {
        if (ModItemFilter.isDisabled(this.resultSlots.getItem(0))) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
        }
    }
}
