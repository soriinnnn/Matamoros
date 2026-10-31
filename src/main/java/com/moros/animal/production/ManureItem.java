package com.moros.animal.production;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;

public class ManureItem extends Item {
    public ManureItem(Item.Properties properties) {
        super(properties);
    }

    @Override @NotNull
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        if (!BoneMealItem.growCrop(context.getItemInHand(), level, blockPos)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        Player player = context.getPlayer();
        if (player != null) {
            player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
        }
        level.levelEvent(1505, blockPos, 15);
        return InteractionResult.CONSUME;
    }
}
