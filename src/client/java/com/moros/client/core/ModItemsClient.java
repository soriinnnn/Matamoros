package com.moros.client.core;

import com.moros.core.registry.ModItems;
import com.moros.feature.equipment.quality.ItemQuality;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.DyedItemColor;

public final class ModItemsClient {
    private ModItemsClient() {}

    public static void initialize() {
        registerTooltips();
        registerItemColors();
    }

    private static void registerTooltips() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (ItemQuality.isQualifiable(stack)) {
                ItemQuality quality = ItemQuality.getQuality(stack);
                lines.add(Math.min(1, lines.size()), quality.getDisplayName());
            }
            if ("patchouli".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace())) {
                for (int i = lines.size() - 1; i >= 1; i--) {
                    if (!lines.get(i).getString().startsWith("Book ID:")) {
                        lines.remove(i);
                    }
                }
            }
        });
    }

    private static void registerItemColors() {
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> 
            tintIndex == 1 ? DyedItemColor.getOrDefault(stack, 0) : -1, ModItems.WOLF_ARMOR
        );
    }
}
