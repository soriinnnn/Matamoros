package com.moros.client.feature.death;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

public final class DeathQuoteHandler {
    private static final List<String> QUOTE_KEYS = List.of(
        "deathScreen.matamoros.quote.1"
    );

    private DeathQuoteHandler() {}

    public static Component getRandomQuote(RandomSource random) {
        if (QUOTE_KEYS.isEmpty()) {
            return Component.empty();
        }
        String key = QUOTE_KEYS.get(random.nextInt(QUOTE_KEYS.size()));
        return Component.translatable(key);
    }
}
