package com.moros.feature.world.loot;

import net.minecraft.world.item.Item;

public record LootEntry(Item item, float chance, int minCount, int maxCount) {}