package com.moros.mixin.inventory;

import com.moros.config.ModConfig;
import com.moros.foundation.registry.ModItems;
import com.moros.feature.workstation.grindstone.DisenchantingHelper;
import com.moros.feature.equipment.item.filter.ModItemFilter;
import com.moros.feature.workstation.grindstone.GrindstoneMenuExtension;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin extends AbstractContainerMenu implements GrindstoneMenuExtension {
    @Unique
    private static final int RESULT_MENU_SLOT = 2;
    @Unique
    private static final int INPUT_SLOT = 0;
    @Unique
    private static final int ADDITIONAL_SLOT = 1;
    @Unique
    private static final int RESULT_SLOT = 0;

    @Shadow @Final
    Container repairSlots;

    @Shadow @Final
    private Container resultSlots;

    @Shadow @Final
    private ContainerLevelAccess access;

    @Unique
    private final DataSlot matamoros$xpRewardSlot = DataSlot.standalone();

    protected GrindstoneMenuMixin(@Nullable MenuType<?> menuType, int i) {
        super(menuType, i);
    }

    @Override
    public int matamoros$getXpReward() {
        return this.matamoros$xpRewardSlot.get();
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void matamoros$init(int i, Inventory inventory, ContainerLevelAccess containerLevelAccess, CallbackInfo ci) {
        this.addDataSlot(this.matamoros$xpRewardSlot);
    }

    @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
    private void matamoros$computeResult(ItemStack itemStack, ItemStack itemStack2, CallbackInfoReturnable<ItemStack> cir) {
        if (ModItemFilter.isDisabled(itemStack) || ModItemFilter.isDisabled(itemStack2)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        boolean firstIsDisenchantable = DisenchantingHelper.isDisenchantableMaterial(itemStack);
        boolean secondIsDisenchantable = DisenchantingHelper.isDisenchantableMaterial(itemStack2);
        if (!firstIsDisenchantable && !secondIsDisenchantable) {
            return;
        }
        if (firstIsDisenchantable && itemStack2.isEmpty() || itemStack.isEmpty() && secondIsDisenchantable) {
            cir.setReturnValue(new ItemStack(ModItems.EXPERIENCE_ORB));
        }
        else {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/GrindstoneMenu;broadcastChanges()V"))
    private void matamoros$createResult(CallbackInfo ci) {
        ItemStack result = this.resultSlots.getItem(RESULT_SLOT);
        if (result.isEmpty()) {
            this.matamoros$xpRewardSlot.set(0);
            return;
        }
        int reward;
        if (result.is(ModItems.EXPERIENCE_ORB)) {
            ItemStack material = !this.repairSlots.getItem(INPUT_SLOT).isEmpty() ? this.repairSlots.getItem(INPUT_SLOT) : this.repairSlots.getItem(ADDITIONAL_SLOT);
            reward = DisenchantingHelper.getXpRewardFromMaterial(material);
        }
        else {
            reward = DisenchantingHelper.getXpRewardFromEnchantment(this.repairSlots.getItem(INPUT_SLOT)) + DisenchantingHelper.getXpRewardFromEnchantment(this.repairSlots.getItem(ADDITIONAL_SLOT));
        }
        this.matamoros$xpRewardSlot.set(reward);
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void matamoros$quickMoveStack(Player player, int i, CallbackInfoReturnable<ItemStack> cir) {
        if (i != RESULT_MENU_SLOT || !this.resultSlots.getItem(RESULT_SLOT).is(ModItems.EXPERIENCE_ORB)) {
            return;
        }
    
        int itemSlot = !this.repairSlots.getItem(INPUT_SLOT).isEmpty() ? INPUT_SLOT : ADDITIONAL_SLOT;
        ItemStack stack = this.repairSlots.getItem(itemSlot);
        if (stack.isEmpty() || !DisenchantingHelper.isDisenchantableMaterial(stack)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        
        int totalXp = stack.getCount() * DisenchantingHelper.getXpRewardFromMaterial(stack);
        stack.setCount(0);
        this.matamoros$xpRewardSlot.set(0);
        this.repairSlots.setItem(itemSlot, ItemStack.EMPTY);
        this.resultSlots.setItem(RESULT_SLOT, ItemStack.EMPTY);
        if (!player.level().isClientSide()) {
            this.access.execute((level, pos) -> DisenchantingHelper.onUseGrindstone(level, pos, totalXp));
        }
        
        this.broadcastChanges();
        cir.setReturnValue(ItemStack.EMPTY);
    }

    @Override
    public void matamoros$onTakeMaterial(Player player, ItemStack resultStack) {
        int itemSlot = !this.repairSlots.getItem(INPUT_SLOT).isEmpty() ? INPUT_SLOT : ADDITIONAL_SLOT;
        ItemStack stack = this.repairSlots.getItem(itemSlot);
        if (stack.isEmpty() || !DisenchantingHelper.isDisenchantableMaterial(stack)) {
            return;
        }
        int reward = DisenchantingHelper.getXpRewardFromMaterial(stack);
        
        stack.shrink(1);
        if (stack.isEmpty()) {
            this.repairSlots.setItem(itemSlot, ItemStack.EMPTY);
        }
        if (!player.level().isClientSide()) {
            this.access.execute((level, pos) -> DisenchantingHelper.onUseGrindstone(level, pos, reward));
        }
        resultStack.setCount(0);
        this.repairSlots.setChanged();
    }
}
