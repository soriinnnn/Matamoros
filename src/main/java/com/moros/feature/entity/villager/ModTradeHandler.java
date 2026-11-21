package com.moros.feature.entity.villager;

import com.moros.foundation.registry.ModItems;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerTrades;

public final class ModTradeHandler {
    private ModTradeHandler() {}

    public static void initialize() {
        TradeOfferHelper.registerWanderingTraderOffers(1, factories -> {
            factories.add(new VillagerTrades.ItemsForEmeralds(ModItems.RICE, 1, 1, 12, 1));
            factories.add(new VillagerTrades.ItemsForEmeralds(ModItems.ONION, 1, 1, 12, 1));
            factories.add(new VillagerTrades.ItemsForEmeralds(ModItems.TOMATO_SEEDS, 1, 1, 12, 1));
            factories.add(new VillagerTrades.ItemsForEmeralds(ModItems.CABBAGE_SEEDS, 1, 1, 12, 1));
            factories.add(new VillagerTrades.ItemsForEmeralds(ModItems.BLUE_BERRY, 1, 1, 12, 1));
        });
    }
}
