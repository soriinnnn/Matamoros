package com.moros.mixin.inventory;

import com.moros.feature.workstation.furnace.FurnaceHandler;
import com.moros.feature.workstation.furnace.heat.FurnaceHeatAccess;
import com.moros.feature.workstation.furnace.heat.FurnaceHeatDataSlot;
import com.moros.feature.workstation.furnace.heat.FurnaceRejectionReason;
import com.moros.feature.workstation.furnace.tier.FurnaceTier;
import com.moros.feature.workstation.furnace.tier.FurnaceTierAccess;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceMenu.class)
public abstract class AbstractFurnaceMenuMixin extends AbstractContainerMenu implements FurnaceTierAccess {
    @Shadow @Final
    private Container container;

    @Unique
    private final DataSlot matamoros$furnaceTierSlot = DataSlot.standalone();

    @Unique
    private DataSlot matamoros$activeFuelHeatSlot;

    protected AbstractFurnaceMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/inventory/MenuType;Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/inventory/RecipeBookType;ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;Lnet/minecraft/world/inventory/ContainerData;)V", at = @At("RETURN"))
    private void matamoros$initTierSlot(MenuType<?> menuType, RecipeType<?> recipeType, RecipeBookType recipeBookType, int containerId, Inventory inventory, Container container, ContainerData data, CallbackInfo ci) {
        this.addDataSlot(this.matamoros$furnaceTierSlot);
        if (container instanceof BlockEntity blockEntity) {
            FurnaceTier tier = FurnaceTier.of(blockEntity.getBlockState().getBlock());
            this.matamoros$furnaceTierSlot.set(tier.getHeatLevel());
        }
        this.matamoros$activeFuelHeatSlot = this.addDataSlot(new FurnaceHeatDataSlot(this.container));
    }

    @Override
    public FurnaceTier matamoros$getFurnaceTier() {
        return FurnaceTier.of(this.matamoros$furnaceTierSlot.get());
    }

    @Override
    public FurnaceRejectionReason matamoros$getRejectionReason() {
        ItemStack input = this.container.getItem(FurnaceHandler.INPUT_SLOT);
        ItemStack fuel = this.container.getItem(FurnaceHandler.FUEL_SLOT);
        int activeFuelHeat = this.matamoros$activeFuelHeatSlot.get();
        return FurnaceRejectionReason.checkRejectionReason(matamoros$getFurnaceTier(), input, fuel, activeFuelHeat);
    }
}
