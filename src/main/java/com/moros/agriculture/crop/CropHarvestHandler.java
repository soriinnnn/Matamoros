package com.moros.agriculture.crop;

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
        
        if (subtractCropSeed(player, level, cropBlock, state, pos, held) || subtractInventorySeed(player, level, cropBlock, state, pos)) {
            replantCrop(player, level, cropBlock, pos);
        }  
        else {
            destroyCrop(player, level, pos);
        }

        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        held.hurtAndBreak(1, player, slot);

        return InteractionResult.SUCCESS;
    }
    
    private static boolean subtractCropSeed(Player player, Level level, CropBlock crop, BlockState state, BlockPos pos, ItemStack held) {
        ServerLevel serverLevel = (ServerLevel) level;
        List<ItemStack> drops = Block.getDrops(state, serverLevel, pos, null, player, held);
        Item seed = crop.getCloneItemStack(level, pos, state).getItem();

        boolean subtracted = false;
        for (ItemStack drop : drops) {
            if (!subtracted && drop.is(seed)) {
                drop.shrink(1);
                subtracted = true;
            }
            if (!drop.isEmpty()) {
                Block.popResource(serverLevel, pos, drop);
            }
        }
        return subtracted;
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
