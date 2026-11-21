package com.moros.mixin.inventory;

import com.moros.feature.workstation.anvil.cost.AnvilCostCalculator;
import com.moros.feature.workstation.anvil.durability.AnvilDurabilityManager;
import com.moros.feature.workstation.anvil.tier.AnvilTier;
import com.moros.feature.workstation.anvil.tier.AnvilTierAccess;
import com.moros.feature.equipment.item.filter.ModItemFilter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu implements AnvilTierAccess {
    @Shadow @Final
    private DataSlot cost;

    @Shadow
    private int repairItemCountCost;

    @Shadow
    private String itemName;

    @Unique
    private final DataSlot matamoros$anvilTierSlot = DataSlot.standalone();

    public AnvilMenuMixin(MenuType<?> menuType, int i, Inventory inventory, ContainerLevelAccess containerLevelAccess) {
        super(menuType, i, inventory, containerLevelAccess);
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("RETURN"))
    private void matamoros$initTierSlot(int i, Inventory inventory, ContainerLevelAccess containerLevelAccess, CallbackInfo ci) {
        this.addDataSlot(this.matamoros$anvilTierSlot);
        containerLevelAccess.execute((level, pos) -> {
            AnvilTier tier = AnvilTier.fromBlockState(level.getBlockState(pos));
            this.matamoros$anvilTierSlot.set(tier.getLevel());
        });
    }

    @Override
    public AnvilTier matamoros$getAnvilTier() {
        int level = this.matamoros$anvilTierSlot.get();
        for (AnvilTier tier : AnvilTier.values()) {
            if (tier.getLevel() == level) {
                return tier;
            }
        }
        return AnvilTier.IRON;
    }

    @Override
    public boolean matamoros$isItemRejected() {
        ItemStack input1 = this.inputSlots.getItem(0);
        ItemStack input2 = this.inputSlots.getItem(1);
        if (input1.isEmpty() && input2.isEmpty()) {
            return false;
        }
        return !matamoros$getAnvilTier().canWork(input1, input2);
    }

    @ModifyConstant(method = "createResult", constant = @Constant(intValue = 40))
    private int matamoros$removeTooExpensiveLimit(int constant) {
        return Integer.MAX_VALUE;
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void matamoros$createResult$head(CallbackInfo ci) {
        if (ModItemFilter.isDisabled(this.inputSlots.getItem(0)) || ModItemFilter.isDisabled(this.inputSlots.getItem(1)) || matamoros$isItemRejected()) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.cost.set(0);
            this.broadcastChanges();
            ci.cancel();
        }
    }

    @Inject(method = "createResult", at = @At("RETURN"))
    private void matamoros$createResult$return(CallbackInfo ci) {
        if (matamoros$isItemRejected()) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.cost.set(0);
            this.broadcastChanges();
            return;
        }

        ItemStack result = this.resultSlots.getItem(0);
        if (!result.isEmpty()) {
            result.remove(DataComponents.REPAIR_COST);
            ItemStack input1 = this.inputSlots.getItem(0);
            ItemStack input2 = this.inputSlots.getItem(1);
            int customCost = AnvilCostCalculator.calculate(input1, input2, result, this.repairItemCountCost, this.itemName);
            if (customCost <= 0) {
                this.resultSlots.setItem(0, ItemStack.EMPTY);
                this.cost.set(0);
            } 
            else {
                this.cost.set(customCost);
            }
            this.broadcastChanges();
        }
    }

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    protected void matamoros$mayPickup(Player player, boolean hasStack, CallbackInfoReturnable<Boolean> cir) {
        if (matamoros$isItemRejected()) {
            cir.setReturnValue(false);
            return;
        }

        int costValue = this.cost.get();
        if (!hasStack || costValue <= 0) {
            cir.setReturnValue(false);
            return;
        }
        cir.setReturnValue(player.isCreative() || player.totalExperience >= costValue);
    }

    @Redirect(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;giveExperienceLevels(I)V"))
    private void matamoros$redirectGiveExperience(Player player, int levels) {
        player.giveExperiencePoints(levels);
    }

    @Inject(method = "onTake", at = @At("HEAD"))
    private void matamoros$onTakeStripRepairCost(Player player, ItemStack stack, CallbackInfo ci) {
        stack.remove(DataComponents.REPAIR_COST);
    }

    @Inject(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ContainerLevelAccess;execute(Ljava/util/function/BiConsumer;)V"), cancellable = true)
    private void matamoros$onTake(Player player, ItemStack stack, CallbackInfo ci) {
        this.access.execute((level, pos) -> {
            if (!(level instanceof ServerLevel serverLevel)) {
                return;
            }

            BlockState state = level.getBlockState(pos);
            if (!AnvilDurabilityManager.isAnvil(state)) {
                level.levelEvent(LevelEvent.SOUND_ANVIL_USED, pos, 0);
                return;
            }
            if (!player.isCreative()) {
                AnvilDurabilityManager.consumeUse(serverLevel, pos, state);
            } 
            else {
                level.levelEvent(LevelEvent.SOUND_ANVIL_USED, pos, 0);
            }
        });
        ci.cancel();
    }
}
