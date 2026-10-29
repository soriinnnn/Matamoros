package com.moros.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.moros.Matamoros;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve("matamoros");
    private static final ModConfig INSTANCE = new ModConfig();

    public AnimalsConfig animals = new AnimalsConfig();
    public DurabilityConfig durability = new DurabilityConfig();
    public FearConfig fear = new FearConfig();
    public ToolsConfig tools = new ToolsConfig();
    public TraitsConfig traits = new TraitsConfig();

    public static ModConfig get() {
        return INSTANCE;
    }

    public static void load() {
        INSTANCE.animals = loadConfig(CONFIG_DIR.resolve("animals.json"), AnimalsConfig.class, AnimalsConfig::new, AnimalsConfig::validate);
        INSTANCE.durability = loadConfig(CONFIG_DIR.resolve("durability.json"), DurabilityConfig.class, DurabilityConfig::new, DurabilityConfig::validate);
        INSTANCE.fear = loadConfig(CONFIG_DIR.resolve("fear.json"), FearConfig.class, FearConfig::new, FearConfig::validate);
        INSTANCE.tools = loadConfig(CONFIG_DIR.resolve("tools.json"), ToolsConfig.class, ToolsConfig::new, ToolsConfig::validate);
        INSTANCE.traits = loadConfig(CONFIG_DIR.resolve("traits.json"), TraitsConfig.class, TraitsConfig::new, TraitsConfig::validate);
    }

    public static void save() {
        saveConfig(CONFIG_DIR.resolve("animals.json"), INSTANCE.animals);
        saveConfig(CONFIG_DIR.resolve("durability.json"), INSTANCE.durability);
        saveConfig(CONFIG_DIR.resolve("fear.json"), INSTANCE.fear);
        saveConfig(CONFIG_DIR.resolve("tools.json"), INSTANCE.tools);
        saveConfig(CONFIG_DIR.resolve("traits.json"), INSTANCE.traits);
    }

    private static <T> T loadConfig(Path path, Class<T> clazz, Supplier<T> defaultSupplier, Predicate<T> validator) {
        if (Files.exists(path)) {
            try (BufferedReader reader = Files.newBufferedReader(path)) {
                T loaded = GSON.fromJson(reader, clazz);
                if (loaded != null) {
                    boolean modified = validator.test(loaded);
                    if (modified) {
                        saveConfig(path, loaded);
                    }
                    return loaded;
                }
            } 
            catch (IOException e) {
                Matamoros.LOGGER.error("Failed to read configuration file: {}", path, e);
            }
        }
        T instance = defaultSupplier.get();
        saveConfig(path, instance);
        return instance;
    }

    private static void saveConfig(Path path, Object config) {
        try {
            Files.createDirectories(path.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                GSON.toJson(config, writer);
            }
        } 
        catch (IOException e) {
            Matamoros.LOGGER.error("Failed to write configuration file: {}", path, e);
        }
    }
}
