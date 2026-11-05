package com.moros.mixin.inventory;

import com.moros.crafting.tier.CraftingTier;
import com.moros.crafting.validation.CraftingTierValidator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
    @ModifyVariable(method = "slotChangedCraftingGrid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultContainer;setItem(ILnet/minecraft/world/item/ItemStack;)V"), argsOnly = false, name = "itemStack")
    private static ItemStack matamoros$validateCraftingTier(ItemStack itemStack, AbstractContainerMenu abstractContainerMenu, Level level, Player player, CraftingContainer craftingContainer) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }
        CraftingTier tier = CraftingTier.HAND;
        if (abstractContainerMenu instanceof CraftingMenu craftingMenu) {
            ContainerLevelAccess access = ((CraftingMenuAccessor) craftingMenu).matamoros$getAccess();
            Block block = access.evaluate((lvl, pos) -> lvl.getBlockState(pos).getBlock()).orElse(Blocks.CRAFTING_TABLE);
            tier = CraftingTier.of(block);
        }
        if (!CraftingTierValidator.canCraft(tier, craftingContainer, itemStack)) {
            return ItemStack.EMPTY;
        }
        return itemStack;
    }
}
