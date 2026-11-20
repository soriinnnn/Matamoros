package com.moros.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.moros.Matamoros;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir().resolve("matamoros");
    private static final ModConfig INSTANCE = new ModConfig();

    public AnimalsConfig animals = new AnimalsConfig();
    public AnvilConfig anvil = new AnvilConfig();
    public DurabilityConfig durability = new DurabilityConfig();
    public EquipmentConfig equipment = new EquipmentConfig();
    public FearConfig fear = new FearConfig();
    public ToolsConfig tools = new ToolsConfig();
    public TraitsConfig traits = new TraitsConfig();
    public EnchantingConfig enchanting = new EnchantingConfig();
    public CraftingConfig crafting = new CraftingConfig();
    public AgricultureConfig agriculture = new AgricultureConfig();
    public PlayerConfig player = new PlayerConfig();
    public MoonConfig moon = new MoonConfig();
    public WeatherConfig weather = new WeatherConfig();
    public WorldConfig world = new WorldConfig();
    public GrindstoneConfig grindstone = new GrindstoneConfig();

    public static ModConfig get() {
        return INSTANCE;
    }

    public static void load() {
        INSTANCE.animals = loadConfig(CONFIG_DIR.resolve("animals.json"), AnimalsConfig.class, AnimalsConfig::new);
        INSTANCE.anvil = loadConfig(CONFIG_DIR.resolve("anvil.json"), AnvilConfig.class, AnvilConfig::new);
        INSTANCE.durability = loadConfig(CONFIG_DIR.resolve("durability.json"), DurabilityConfig.class, DurabilityConfig::new);
        INSTANCE.equipment = loadConfig(CONFIG_DIR.resolve("equipment.json"), EquipmentConfig.class, EquipmentConfig::new);
        INSTANCE.fear = loadConfig(CONFIG_DIR.resolve("fear.json"), FearConfig.class, FearConfig::new);
        INSTANCE.tools = loadConfig(CONFIG_DIR.resolve("tools.json"), ToolsConfig.class, ToolsConfig::new);
        INSTANCE.traits = loadConfig(CONFIG_DIR.resolve("traits.json"), TraitsConfig.class, TraitsConfig::new);
        INSTANCE.enchanting = loadConfig(CONFIG_DIR.resolve("enchanting.json"), EnchantingConfig.class, EnchantingConfig::new);
        INSTANCE.crafting = loadConfig(CONFIG_DIR.resolve("crafting.json"), CraftingConfig.class, CraftingConfig::new);
        INSTANCE.agriculture = loadConfig(CONFIG_DIR.resolve("agriculture.json"), AgricultureConfig.class, AgricultureConfig::new);
        INSTANCE.player = loadConfig(CONFIG_DIR.resolve("player.json"), PlayerConfig.class, PlayerConfig::new);
        INSTANCE.moon = loadConfig(CONFIG_DIR.resolve("moon.json"), MoonConfig.class, MoonConfig::new);
        INSTANCE.weather = loadConfig(CONFIG_DIR.resolve("weather.json"), WeatherConfig.class, WeatherConfig::new);
        INSTANCE.world = loadConfig(CONFIG_DIR.resolve("world.json"), WorldConfig.class, WorldConfig::new);
        INSTANCE.grindstone = loadConfig(CONFIG_DIR.resolve("grindstone.json"), GrindstoneConfig.class, GrindstoneConfig::new);
    }

    public static void save() {
        saveConfig(CONFIG_DIR.resolve("animals.json"), INSTANCE.animals);
        saveConfig(CONFIG_DIR.resolve("anvil.json"), INSTANCE.anvil);
        saveConfig(CONFIG_DIR.resolve("durability.json"), INSTANCE.durability);
        saveConfig(CONFIG_DIR.resolve("equipment.json"), INSTANCE.equipment);
        saveConfig(CONFIG_DIR.resolve("fear.json"), INSTANCE.fear);
        saveConfig(CONFIG_DIR.resolve("tools.json"), INSTANCE.tools);
        saveConfig(CONFIG_DIR.resolve("traits.json"), INSTANCE.traits);
        saveConfig(CONFIG_DIR.resolve("enchanting.json"), INSTANCE.enchanting);
        saveConfig(CONFIG_DIR.resolve("crafting.json"), INSTANCE.crafting);
        saveConfig(CONFIG_DIR.resolve("agriculture.json"), INSTANCE.agriculture);
        saveConfig(CONFIG_DIR.resolve("player.json"), INSTANCE.player);
        saveConfig(CONFIG_DIR.resolve("moon.json"), INSTANCE.moon);
        saveConfig(CONFIG_DIR.resolve("weather.json"), INSTANCE.weather);
        saveConfig(CONFIG_DIR.resolve("world.json"), INSTANCE.world);
        saveConfig(CONFIG_DIR.resolve("grindstone.json"), INSTANCE.grindstone);
    }

    private static <T> T loadConfig(Path path, Class<T> clazz, Supplier<T> defaultSupplier) {
        if (Files.exists(path)) {
            try (BufferedReader reader = Files.newBufferedReader(path)) {
                T loaded = GSON.fromJson(reader, clazz);
                if (loaded != null) {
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
