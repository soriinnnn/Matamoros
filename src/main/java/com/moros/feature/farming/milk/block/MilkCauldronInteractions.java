package com.moros.feature.farming.milk.block;

import com.moros.foundation.registry.ModBlocks;
import com.moros.foundation.registry.ModItems;
import java.util.Map;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.gameevent.GameEvent;

public final class MilkCauldronInteractions {
    public static final CauldronInteraction.InteractionMap MILK = CauldronInteraction.newInteractionMap("matamoros:milk");

    private MilkCauldronInteractions() {}

    public static void initialize() {
        Map<Item, CauldronInteraction> emptyMap = CauldronInteraction.EMPTY.map();
        
        emptyMap.put(Items.MILK_BUCKET, (state, level, pos, player, hand, stack) -> 
            CauldronInteraction.emptyBucket(level, pos, player, hand, stack, ModBlocks.MILK_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY));

        emptyMap.put(ModItems.MILK_BOWL, (state, level, pos, player, hand, stack) -> {
            if (level.isClientSide()) {
                return ItemInteractionResult.sidedSuccess(true);
            }
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BOWL)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            level.setBlockAndUpdate(pos, ModBlocks.MILK_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 1));
            level.playSound(null, pos, SoundEvents.COW_MILK, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            return ItemInteractionResult.sidedSuccess(false);
        });

        emptyMap.put(ModItems.MILK_BOTTLE, (state, level, pos, player, hand, stack) -> {
            if (level.isClientSide()) {
                return ItemInteractionResult.sidedSuccess(true);
            }
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            level.setBlockAndUpdate(pos, ModBlocks.MILK_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 1));
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            return ItemInteractionResult.sidedSuccess(false);
        });

        Map<Item, CauldronInteraction> milkMap = MILK.map();
        CauldronInteraction.addDefaultInteractions(milkMap);

        milkMap.put(Items.BUCKET, (state, level, pos, player, hand, stack) -> 
            CauldronInteraction.fillBucket(state, level, pos, player, hand, stack, new ItemStack(Items.MILK_BUCKET), s -> s.getValue(LayeredCauldronBlock.LEVEL) == 3, SoundEvents.BUCKET_FILL));

        milkMap.put(Items.MILK_BUCKET, (state, level, pos, player, hand, stack) -> {
            if (state.getValue(LayeredCauldronBlock.LEVEL) < 3) {
                return CauldronInteraction.emptyBucket(level, pos, player, hand, stack, state.setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        });

        milkMap.put(Items.GLASS_BOTTLE, (state, level, pos, player, hand, stack) -> {
            if (level.isClientSide()) {
                return ItemInteractionResult.sidedSuccess(true);
            }
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.MILK_BOTTLE)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            return ItemInteractionResult.sidedSuccess(false);
        });

        milkMap.put(ModItems.MILK_BOTTLE, (state, level, pos, player, hand, stack) -> {
            int currentLevel = state.getValue(LayeredCauldronBlock.LEVEL);
            if (currentLevel < 3) {
                if (level.isClientSide()) {
                    return ItemInteractionResult.sidedSuccess(true);
                }
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                level.setBlockAndUpdate(pos, state.setValue(LayeredCauldronBlock.LEVEL, currentLevel + 1));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
                return ItemInteractionResult.sidedSuccess(false);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        });

        milkMap.put(Items.BOWL, (state, level, pos, player, hand, stack) -> {
            if (level.isClientSide()) {
                return ItemInteractionResult.sidedSuccess(true);
            }
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.MILK_BOWL)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            level.playSound(null, pos, SoundEvents.COW_MILK, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            return ItemInteractionResult.sidedSuccess(false);
        });

        milkMap.put(ModItems.MILK_BOWL, (state, level, pos, player, hand, stack) -> {
            int currentLevel = state.getValue(LayeredCauldronBlock.LEVEL);
            if (currentLevel < 3) {
                if (level.isClientSide()) {
                    return ItemInteractionResult.sidedSuccess(true);
                }
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BOWL)));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                level.setBlockAndUpdate(pos, state.setValue(LayeredCauldronBlock.LEVEL, currentLevel + 1));
                level.playSound(null, pos, SoundEvents.COW_MILK, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
                return ItemInteractionResult.sidedSuccess(false);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        });
    }
}
