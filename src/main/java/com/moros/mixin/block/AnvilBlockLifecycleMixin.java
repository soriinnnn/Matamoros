package com.moros.mixin.block;

import com.moros.anvil.durability.AnvilDurabilityManager;
import com.moros.config.ModConfig;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class AnvilBlockLifecycleMixin {
    @Inject(method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;", at = @At("RETURN"))
    private static void matamoros$onGetDrops(BlockState state, ServerLevel level, BlockPos pos, BlockEntity blockEntity, Entity entity, ItemStack tool, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!AnvilDurabilityManager.isAnvil(state)) {
            return;
        }

        int durability = AnvilDurabilityManager.getDurability(level, pos, state);
        int maxDurability = ModConfig.get().anvil.maxDurability;
        int damage = Math.max(0, maxDurability - durability);

        for (ItemStack stack : cir.getReturnValue()) {
            if (stack.is(Blocks.ANVIL.asItem()) || stack.is(Blocks.CHIPPED_ANVIL.asItem()) || stack.is(Blocks.DAMAGED_ANVIL.asItem())) {
                stack.set(DataComponents.MAX_STACK_SIZE, 1);
                stack.set(DataComponents.MAX_DAMAGE, maxDurability);
                stack.set(DataComponents.DAMAGE, damage);
            }
        }
        AnvilDurabilityManager.remove(level, pos);
    }

    @Inject(method = "setPlacedBy", at = @At("HEAD"))
    private void matamoros$onSetPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack, CallbackInfo ci) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel) || !AnvilDurabilityManager.isAnvil(state)) {
            return;
        }

        int maxDurability = ModConfig.get().anvil.maxDurability;
        int durability;
        if (stack.has(DataComponents.DAMAGE)) {
            int damage = stack.getOrDefault(DataComponents.DAMAGE, 0);
            durability = Math.max(1, maxDurability - damage);
        } 
        else if (state.is(Blocks.DAMAGED_ANVIL)) {
            durability = ModConfig.get().anvil.damagedThreshold;
        } 
        else if (state.is(Blocks.CHIPPED_ANVIL)) {
            durability = ModConfig.get().anvil.chippedThreshold;
        } 
        else {
            durability = maxDurability;
        }
        AnvilDurabilityManager.setDurability(serverLevel, pos, durability);
    }

    @Inject(method = "playerWillDestroy", at = @At("HEAD"))
    private void matamoros$onPlayerWillDestroy(Level level, BlockPos pos, BlockState state, Player player, CallbackInfoReturnable<BlockState> cir) {
        if (!level.isClientSide() && player.isCreative() && level instanceof ServerLevel serverLevel && AnvilDurabilityManager.isAnvil(state)) {
            AnvilDurabilityManager.remove(serverLevel, pos);
        }
    }

    @Inject(method = "wasExploded", at = @At("HEAD"))
    private void matamoros$onWasExploded(Level level, BlockPos pos, Explosion explosion, CallbackInfo ci) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && AnvilDurabilityManager.isAnvil(level.getBlockState(pos))) {
            AnvilDurabilityManager.remove(serverLevel, pos);
        }
    }
}
