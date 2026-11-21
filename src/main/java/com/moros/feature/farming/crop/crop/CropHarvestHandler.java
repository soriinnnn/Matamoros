package com.moros.feature.farming.crop.crop;

import com.moros.foundation.tag.ModTags;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public final class CropHarvestHandler {
    private CropHarvestHandler() {}

    public static void initialize() {
        UseBlockCallback.EVENT.register(CropHarvestHandler::onUseBlock);
    }

    public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof HoeItem)) {
            return InteractionResult.PASS;
        }

        BlockPos pos = hitResult.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CropBlock cropBlock)) {
            return InteractionResult.PASS;
        }
        if (CropBlightHandler.isBlighted(state) || !cropBlock.isMaxAge(state)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ServerLevel server = (ServerLevel) level;
        List<ItemStack> drops = Block.getDrops(state, server, pos, null, player, held);

        boolean canReplant = false;
        if (state.is(ModTags.Blocks.PERENNIAL_CROPS)) {
            Item seed = cropBlock.getCloneItemStack(level, pos, state).getItem();
            drops.removeIf(stack -> stack.is(seed));
            canReplant = true;
        } 
        else if (subtractCropSeed(drops, server, cropBlock, state, pos) || subtractInventorySeed(player, level, cropBlock, state, pos)) {
            canReplant = true;
        }

        dropResources(drops, server, pos);
        if (canReplant) {
            replantCrop(player, level, cropBlock, pos);
        }
        else {
            destroyCrop(player, level, pos);
        }

        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        held.hurtAndBreak(1, player, slot);

        return InteractionResult.SUCCESS;
    }

    private static void dropResources(List<ItemStack> resources, ServerLevel level, BlockPos pos) {
        for (ItemStack resource : resources) {
            if (!resource.isEmpty()) {
                Block.popResource(level, pos, resource);
            }
        }
    }
    
    private static boolean subtractCropSeed(List<ItemStack> resources, Level level, CropBlock crop, BlockState state, BlockPos pos) {
        Item seed = crop.getCloneItemStack(level, pos, state).getItem();
        for (ItemStack resource : resources) {
            if (resource.is(seed)) {
                resource.shrink(1);
                return true;
            }
        }
        return false;
    }
    
    private static boolean subtractInventorySeed(Player player, Level level, CropBlock crop, BlockState state, BlockPos pos) {
        if (player.isCreative()) {
            return true;
        }
        Item seed = crop.getCloneItemStack(level, pos, state).getItem();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(seed)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }
    
    private static void replantCrop(Player player, Level level, CropBlock crop, BlockPos pos) {
        BlockState state = crop.getStateForAge(0);
        level.setBlock(pos, state, Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
    }
    
    private static void destroyCrop(Player player, Level level, BlockPos pos) {
        level.removeBlock(pos, false);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, Blocks.AIR.defaultBlockState()));
    }
}
