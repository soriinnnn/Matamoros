package com.moros.feature.workstation.anvil.interaction;

import com.moros.feature.workstation.anvil.durability.AnvilDurabilityManager;
import com.moros.foundation.registry.ModBlocks;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class AnvilInteractionHandler {
    private AnvilInteractionHandler() {
    }

    public static void initialize() {
        UseBlockCallback.EVENT.register(AnvilInteractionHandler::onUseBlock);
    }

    private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        ItemStack held = player.getItemInHand(hand);
        BlockPos pos = hitResult.getBlockPos();
        BlockState state = level.getBlockState(pos);
        
        if (!AnvilDurabilityManager.isDamaged(state) && !AnvilDurabilityManager.isChipped(state) || !player.isCrouching()) {
            return InteractionResult.PASS;
        }
        if (AnvilDurabilityManager.isIronAnvil(state) && !held.is(Items.IRON_BLOCK) || AnvilDurabilityManager.isMithrilAnvil(state) && !held.is(ModBlocks.MITHRIL_BLOCK.asItem())) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        
        boolean repaired = AnvilDurabilityManager.repairWithBlock(serverLevel, pos, state);
        if (!repaired) {
            return InteractionResult.PASS;
        }
        if (!player.isCreative()) {
            held.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
