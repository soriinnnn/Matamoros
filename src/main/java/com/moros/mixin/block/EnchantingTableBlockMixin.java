package com.moros.mixin.block;

import com.moros.feature.workstation.enchanting.block.TieredEnchantingTableBlock;
import com.moros.feature.workstation.enchanting.menu.TieredEnchantmentMenu;
import com.moros.feature.workstation.enchanting.tier.EnchantingTier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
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

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void matamoros$onUseWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (!player.isCrouching()) {
            return;
        }
        if (level.isClientSide()) {
            cir.setReturnValue(InteractionResult.SUCCESS);
            return;
        }
        player.displayClientMessage(Component.translatable("actionbar.matamoros.enchanting.experience", player.totalExperience).withStyle(ChatFormatting.GREEN), true);
        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.5F, 1.2F);
        cir.setReturnValue(InteractionResult.CONSUME);
    }
}
