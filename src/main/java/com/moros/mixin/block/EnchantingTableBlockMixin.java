package com.moros.mixin.block;

import com.moros.enchanting.block.TieredEnchantingTableBlock;
import com.moros.enchanting.menu.TieredEnchantmentMenu;
import com.moros.enchanting.tier.EnchantingTier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantingTableBlock.class)
public abstract class EnchantingTableBlockMixin {
    @Inject(method = "getMenuProvider", at = @At("HEAD"), cancellable = true)
    private void matamoros$useTieredEnchantmentMenu(BlockState state, Level level, BlockPos pos, CallbackInfoReturnable<MenuProvider> cir) {
        if (state.getBlock() instanceof TieredEnchantingTableBlock) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof Nameable nameable)) {
            return;
        }
        Component title = nameable.getDisplayName();
        cir.setReturnValue(new SimpleMenuProvider((syncId, inventory, player) -> new TieredEnchantmentMenu(syncId, inventory, ContainerLevelAccess.create(level, pos), EnchantingTier.DIAMOND), title));
    }
}
