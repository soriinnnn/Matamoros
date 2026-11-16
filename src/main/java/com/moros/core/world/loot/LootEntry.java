package com.moros.core.world.loot;

import net.minecraft.world.item.Item;

public record LootEntry(Item item, float chance, int minCount, int maxCount) {}