package com.moros.client.feature.death;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

public final class DeathQuoteHandler {
    private static final List<String> QUOTE_KEYS = List.of(
        "deathScreen.matamoros.quote.1",
        "deathScreen.matamoros.quote.2",
        "deathScreen.matamoros.quote.3",
        "deathScreen.matamoros.quote.4",
        "deathScreen.matamoros.quote.5",
        "deathScreen.matamoros.quote.6",
        "deathScreen.matamoros.quote.7",
        "deathScreen.matamoros.quote.8",
        "deathScreen.matamoros.quote.9",
        "deathScreen.matamoros.quote.10",
        "deathScreen.matamoros.quote.11",
        "deathScreen.matamoros.quote.12",
        "deathScreen.matamoros.quote.13",
        "deathScreen.matamoros.quote.14",
        "deathScreen.matamoros.quote.15",
        "deathScreen.matamoros.quote.16",
        "deathScreen.matamoros.quote.17",
        "deathScreen.matamoros.quote.18",
        "deathScreen.matamoros.quote.19",
        "deathScreen.matamoros.quote.20",
        "deathScreen.matamoros.quote.21",
        "deathScreen.matamoros.quote.22",
        "deathScreen.matamoros.quote.23",
        "deathScreen.matamoros.quote.24",
        "deathScreen.matamoros.quote.25",
        "deathScreen.matamoros.quote.26",
        "deathScreen.matamoros.quote.27",
        "deathScreen.matamoros.quote.28",
        "deathScreen.matamoros.quote.29",
        "deathScreen.matamoros.quote.30",
        "deathScreen.matamoros.quote.31",
        "deathScreen.matamoros.quote.32",
        "deathScreen.matamoros.quote.33",
        "deathScreen.matamoros.quote.34",
        "deathScreen.matamoros.quote.35",
        "deathScreen.matamoros.quote.36",
        "deathScreen.matamoros.quote.37",
        "deathScreen.matamoros.quote.38",
        "deathScreen.matamoros.quote.39",
        "deathScreen.matamoros.quote.40",
        "deathScreen.matamoros.quote.41",
        "deathScreen.matamoros.quote.42",
        "deathScreen.matamoros.quote.43",
        "deathScreen.matamoros.quote.44",
        "deathScreen.matamoros.quote.45",
        "deathScreen.matamoros.quote.46",
        "deathScreen.matamoros.quote.47",
        "deathScreen.matamoros.quote.48",
        "deathScreen.matamoros.quote.49",
        "deathScreen.matamoros.quote.50",
        "deathScreen.matamoros.quote.51",
        "deathScreen.matamoros.quote.52",
        "deathScreen.matamoros.quote.53",
        "deathScreen.matamoros.quote.54",
        "deathScreen.matamoros.quote.55",
        "deathScreen.matamoros.quote.56",
        "deathScreen.matamoros.quote.57",
        "deathScreen.matamoros.quote.58",
        "deathScreen.matamoros.quote.59",
        "deathScreen.matamoros.quote.60",
        "deathScreen.matamoros.quote.61",
        "deathScreen.matamoros.quote.62",
        "deathScreen.matamoros.quote.63",
        "deathScreen.matamoros.quote.64",
        "deathScreen.matamoros.quote.65",
        "deathScreen.matamoros.quote.66",
        "deathScreen.matamoros.quote.67",
        "deathScreen.matamoros.quote.68",
        "deathScreen.matamoros.quote.69", 
        "deathScreen.matamoros.quote.70"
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
