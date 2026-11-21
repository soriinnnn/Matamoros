package com.moros.mixin.inventory;

import com.moros.foundation.tag.ModTags;
import com.moros.feature.workstation.crafting.tier.CraftingTier;
import com.moros.feature.workstation.crafting.time.CraftingProgressAccess;
import com.moros.feature.workstation.crafting.time.CraftingSpeedCalculator;
import com.moros.feature.workstation.crafting.validation.CraftingTierValidator;
import com.moros.feature.equipment.quality.ItemQuality;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin extends AbstractContainerMenu implements CraftingProgressAccess {
    @Unique
    private static final int RESULT_SLOT = 0;
    @Unique
    private static final int CRAFTING_SOUND_COOLDOWN = 10;

    @Shadow @Final private CraftingContainer craftSlots;
    @Shadow @Final private ResultContainer resultSlots;
    @Shadow @Final private ContainerLevelAccess access;
    @Shadow @Final private Player player;

    @Unique
    private final DataSlot matamoros$progressSlot = DataSlot.standalone();
    @Unique
    private final DataSlot matamoros$totalTicksSlot = DataSlot.standalone();
    @Unique
    private final DataSlot matamoros$tierSlot = DataSlot.standalone();

    @Unique
    private int matamoros$craftProgress;
    @Unique
    private int matamoros$totalCraftTicks;
    @Unique
    private boolean matamoros$isCrafting;
    @Unique
    private Item matamoros$targetItem;
    @Unique
    private long matamoros$lastSoundTick;

    public CraftingMenuMixin(int i, Inventory inventory, ContainerLevelAccess containerLevelAccess) {
        super(null, i);
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("RETURN"))
    private void matamoros$init(int i, Inventory inventory, ContainerLevelAccess containerLevelAccess, CallbackInfo ci) {
        this.addDataSlot(this.matamoros$progressSlot);
        this.addDataSlot(this.matamoros$totalTicksSlot);
        this.addDataSlot(this.matamoros$tierSlot);
        containerLevelAccess.execute((level, pos) -> {
            CraftingTier tier = CraftingTier.of(level.getBlockState(pos).getBlock());
            this.matamoros$tierSlot.set(tier.ordinal());
        });
    }

    @Unique
    private CraftingTier matamoros$getTier() {
        int ordinal = this.matamoros$tierSlot.get();
        if (ordinal >= 0 && ordinal < CraftingTier.values().length) {
            return CraftingTier.values()[ordinal];
        }
        return CraftingTier.IRON;
    }

    @Override
    public CraftingTier matamoros$getCraftingTier() {
        return matamoros$getTier();
    }

    @Override
    public boolean matamoros$isRejected() {
        ItemStack result = this.resultSlots.getItem(RESULT_SLOT);
        if (result.isEmpty()) {
            return false;
        }
        return !CraftingTierValidator.canCraft(matamoros$getTier(), this.craftSlots, result);
    }

    @Override
    public int matamoros$getCraftProgress() {
        return this.matamoros$progressSlot.get();
    }

    @Override
    public int matamoros$getTotalCraftTicks() {
        return this.matamoros$totalTicksSlot.get();
    }

    @Override
    public boolean matamoros$isCrafting() {
        if (this.player.level().isClientSide()) {
            return this.matamoros$totalTicksSlot.get() > 0;
        }
        return this.matamoros$isCrafting;
    }

    @Override
    public void matamoros$startCrafting() {
        ItemStack result = this.resultSlots.getItem(RESULT_SLOT);
        if (result.isEmpty()) {
            return;
        }
        CraftingTier tier = matamoros$getTier();
        if (!CraftingTierValidator.canCraft(tier, this.craftSlots, result)) {
            return;
        }
        this.matamoros$targetItem = result.getItem();
        this.matamoros$totalCraftTicks = CraftingSpeedCalculator.calculateRequiredTicks(this.craftSlots, tier, this.player);
        this.matamoros$craftProgress = 0;
        this.matamoros$isCrafting = true;
        this.matamoros$progressSlot.set(0);
        this.matamoros$totalTicksSlot.set(this.matamoros$totalCraftTicks);
    }

    @Override
    public void matamoros$stopCrafting() {
        this.matamoros$isCrafting = false;
        this.matamoros$targetItem = null;
        this.matamoros$craftProgress = 0;
        this.matamoros$totalCraftTicks = 0;
        this.matamoros$progressSlot.set(0);
        this.matamoros$totalTicksSlot.set(0);
    }

    @Override
    public void matamoros$tickCrafting() {
        if (!this.matamoros$isCrafting || this.player.level().isClientSide()) {
            return;
        }
        ItemStack result = this.resultSlots.getItem(RESULT_SLOT);
        if (result.isEmpty() || this.matamoros$targetItem == null || !result.is(this.matamoros$targetItem)) {
            matamoros$stopCrafting();
            return;
        }
        CraftingTier tier = matamoros$getTier();
        if (!CraftingTierValidator.canCraft(tier, this.craftSlots, result)) {
            matamoros$stopCrafting();
            return;
        }
        this.matamoros$craftProgress++;
        this.matamoros$progressSlot.set(this.matamoros$craftProgress);
        if (this.matamoros$craftProgress >= this.matamoros$totalCraftTicks) {
            matamoros$completeCraft(tier);
        }
    }

    @Unique
    private void matamoros$completeCraft(CraftingTier tier) {
        ItemStack result = this.resultSlots.getItem(RESULT_SLOT);
        if (result.isEmpty() || this.matamoros$targetItem == null || !result.is(this.matamoros$targetItem)) {
            matamoros$stopCrafting();
            return;
        }
        
        ItemStack crafted = result.copy();
        Slot slot = this.getSlot(RESULT_SLOT);
        slot.onTake(this.player, result);
        if (!this.player.getInventory().add(crafted)) {
            this.player.drop(crafted, false);
        }
        long currentTick = this.player.level().getGameTime();
        if (currentTick - this.matamoros$lastSoundTick >= CRAFTING_SOUND_COOLDOWN) {
            this.player.level().playSound(null, this.player.getX(), this.player.getY(), this.player.getZ(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.2F, 1.0F);
            this.matamoros$lastSoundTick = currentTick;
        }

        ItemStack next = this.resultSlots.getItem(RESULT_SLOT);
        if (!next.isEmpty() && next.is(this.matamoros$targetItem) && CraftingTierValidator.canCraft(tier, this.craftSlots, next) && !ItemQuality.isQualifiable(next)) {
            this.matamoros$craftProgress = 0;
            this.matamoros$totalCraftTicks = CraftingSpeedCalculator.calculateRequiredTicks(this.craftSlots, tier, this.player);
            this.matamoros$progressSlot.set(0);
            this.matamoros$totalTicksSlot.set(this.matamoros$totalCraftTicks);
        } 
        else {
            matamoros$stopCrafting();
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void matamoros$removed(Player player, CallbackInfo ci) {
        if (!player.level().isClientSide()) {
            matamoros$stopCrafting();
        }
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void matamoros$quickMoveStack(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        if (slotIndex == RESULT_SLOT && !player.isCreative()) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void matamoros$stillValid(Player player, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(this.access.evaluate((level, pos) -> level.getBlockState(pos).is(ModTags.Blocks.CRAFTING_TABLES) && player.canInteractWithBlock(pos, 4.0), true));
    }
}
