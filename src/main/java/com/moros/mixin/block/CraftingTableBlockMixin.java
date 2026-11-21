package com.moros.mixin.block;

import com.moros.feature.workstation.crafting.tier.CraftingTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.CraftingTableBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CraftingTableBlock.class)
public abstract class CraftingTableBlockMixin {
    @ModifyArg(method = "getMenuProvider", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/SimpleMenuProvider;<init>(Lnet/minecraft/world/inventory/MenuConstructor;Lnet/minecraft/network/chat/Component;)V"), index = 1)
    private Component matamoros$useIronCraftingTitle(Component original) {
        return CraftingTier.IRON.getDisplayName();
    }
}
