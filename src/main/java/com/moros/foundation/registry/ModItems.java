package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.foundation.registry.ModBlocks;
import com.moros.foundation.registry.ModEntities;
import com.moros.feature.equipment.item.DaggerItem;
import com.moros.feature.equipment.item.HammerItem;
import com.moros.feature.farming.milk.item.LingeringMilkBottleItem;
import com.moros.feature.entity.animal.production.ManureItem;
import com.moros.feature.farming.milk.item.MilkArrowItem;
import com.moros.feature.farming.milk.item.MilkBottleItem;
import com.moros.feature.farming.milk.item.MilkBowlItem;
import com.moros.feature.equipment.item.ModArmorItem;
import com.moros.feature.equipment.item.ModAxeItem;
import com.moros.feature.equipment.item.ModHoeItem;
import com.moros.feature.equipment.item.ModPickaxeItem;
import com.moros.feature.equipment.item.ModShovelItem;
import com.moros.feature.equipment.item.ModSwordItem;
import com.moros.feature.farming.milk.item.SplashMilkBottleItem;
import com.moros.feature.equipment.material.ModArmorMaterials;
import com.moros.feature.equipment.material.ModMaterialTiers;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;

public final class ModItems {
    private ModItems() {}

    public static final Item COPPER_NUGGET = registerItem("copper_nugget", new Item(new Item.Properties()));
    public static final Item SILVER_NUGGET = registerItem("silver_nugget", new Item(new Item.Properties()));
    public static final Item ANCIENT_METAL_NUGGET = registerItem("ancient_metal_nugget", new Item(new Item.Properties()));
    public static final Item MITHRIL_NUGGET = registerItem("mithril_nugget", new Item(new Item.Properties()));
    public static final Item ADAMANTIUM_NUGGET = registerItem("adamantium_nugget", new Item(new Item.Properties()));

    public static final Item RAW_SILVER = registerItem("raw_silver", new Item(new Item.Properties()));
    public static final Item RAW_MITHRIL = registerItem("raw_mithril", new Item(new Item.Properties()));
    public static final Item RAW_ADAMANTIUM = registerItem("raw_adamantium", new Item(new Item.Properties()));

    public static final Item SILVER_INGOT = registerItem("silver_ingot", new Item(new Item.Properties()));
    public static final Item ANCIENT_METAL_INGOT = registerItem("ancient_metal_ingot", new Item(new Item.Properties()));
    public static final Item MITHRIL_INGOT = registerItem("mithril_ingot", new Item(new Item.Properties()));
    public static final Item ADAMANTIUM_INGOT = registerItem("adamantium_ingot", new Item(new Item.Properties()));

    public static final Item FLINT_SHARD = registerItem("flint_shard", new Item(new Item.Properties()));
    public static final Item DIAMOND_SHARD = registerItem("diamond_shard", new Item(new Item.Properties()));
    public static final Item EMERALD_SHARD = registerItem("emerald_shard", new Item(new Item.Properties()));
    public static final Item EXPERIENCE_ORB = registerItem("experience_orb", new Item(new Item.Properties().stacksTo(1)));
    public static final Item LEATHER_CORD = registerItem("leather_cord", new Item(new Item.Properties()));
    public static final Item BLACK_SLIME_BALL = registerItem("black_slime_ball", new Item(new Item.Properties()));
    public static final Item MANURE = registerItem("manure", new ManureItem(new Item.Properties()));
    public static final Item BLUE_BERRY = registerCrop("blue_berry", new ItemNameBlockItem(ModBlocks.BLUE_BERRY_BUSH, new Item.Properties().food(Foods.SWEET_BERRIES)), 0.3F);
    public static final Item ONION = registerCrop("onion", new ItemNameBlockItem(ModBlocks.ONION, new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4F).build())), 0.65F);
    public static final Item TOMATO_SEEDS = registerCrop("tomato_seeds", new ItemNameBlockItem(ModBlocks.TOMATO, new Item.Properties()), 0.3F);
    public static final Item TOMATO = registerCrop("tomato", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build())), 0.65F);
    public static final Item CABBAGE_SEEDS = registerCrop("cabbage_seeds", new ItemNameBlockItem(ModBlocks.CABBAGE, new Item.Properties()), 0.3F);
    public static final Item CABBAGE = registerCrop("cabbage", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4F).build())), 0.65F);
    public static final Item CABBAGE_LEAF = registerCrop("cabbage_leaf", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2F).build())), 0.3F);
    public static final Item RICE = registerCrop("rice", new ItemNameBlockItem(ModBlocks.RICE, new Item.Properties()), 0.65F);
    public static final Item PUMPKIN_SLICE = registerFood("pumpkin_slice", new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build(), 0.5F);
    public static final Item BARBECUE_STICK = registerFood("barbecue_stick", new FoodProperties.Builder().nutrition(8).saturationModifier(1.2F).usingConvertsTo(Items.STICK).build(), 0.0F);
    public static final Item FRIED_EGG = registerFood("fried_egg", new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build(), 0.0F);
    public static final Item EGG_SANDWICH = registerFood("egg_sandwich", new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build(), 0.0F);
    public static final Item CHICKEN_SANDWICH = registerFood("chicken_sandwich", new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build(), 0.0F);
    public static final Item HAMBURGER = registerFood("hamburger", new FoodProperties.Builder().nutrition(11).saturationModifier(0.8F).build(), 0.0F);
    public static final Item BACON_SANDWICH = registerFood("bacon_sandwich", new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build(), 0.0F);
    public static final Item MUTTON_WRAP = registerFood("mutton_wrap", new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build(), 0.0F);
    public static final Item TROPICAL_FISH_ROLL = registerFood("tropical_fish_roll", new FoodProperties.Builder().nutrition(7).saturationModifier(0.8F).build(), 0.0F);
    public static final Item KELP_ROLL = registerFood("kelp_roll", new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F).build(), 0.0F);
    public static final Item KELP_ROLL_SLICE = registerFood("kelp_roll_slice", new FoodProperties.Builder().nutrition(4).saturationModifier(0.8F).build(), 0.0F);
    public static final Item FRUIT_SALAD = registerItem("fruit_salad", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).effect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0), 1.0F).usingConvertsTo(Items.BOWL).build()).craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item MIXED_SALAD = registerItem("mixed_salad", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).usingConvertsTo(Items.BOWL).build()).craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item NETHER_SALAD = registerItem("nether_salad", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).effect(new MobEffectInstance(MobEffects.CONFUSION, 300, 0), 1.0F).usingConvertsTo(Items.BOWL).build()).craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item CHICKEN_SOUP = registerItem("chicken_soup", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(1.0F).usingConvertsTo(Items.BOWL).build()).craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item VEGETABLE_SOUP = registerItem("vegetable_soup", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(1.0F).usingConvertsTo(Items.BOWL).build()).craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item FISH_STEW = registerItem("fish_stew", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(1.0F).usingConvertsTo(Items.BOWL).build()).craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item FRIED_RICE = registerItem("fried_rice", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(1.0F).usingConvertsTo(Items.BOWL).build()).craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item PUMPKIN_SOUP = registerItem("pumpkin_soup", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(1.0F).usingConvertsTo(Items.BOWL).build()).craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item APPLE_PIE = registerItem("apple_pie", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0), 1.0F).build())));
    public static final Item CHOCOLATE_PIE = registerItem("chocolate_pie", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0), 1.0F).build())));
    public static final Item SWEET_BERRY_CHEESECAKE = registerItem("sweet_berry_cheesecake", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0), 1.0F).build())));
    public static final Item BLUE_BERRY_CHEESECAKE = registerItem("blue_berry_cheesecake", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0), 1.0F).build())));
    public static final Item GLOW_BERRY_CHEESECAKE = registerItem("glow_berry_cheesecake", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0), 1.0F).build())));
    public static final Item CHEESE = registerItem("cheese", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.8F).build())));
    public static final Item HONEY_COOKIE = registerFood("honey_cookie", new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build(), 0.85F);
    public static final Item SWEET_BERRY_COOKIE = registerFood("sweet_berry_cookie", new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build(), 0.85F);
    public static final Item BLUE_BERRY_COOKIE = registerFood("blue_berry_cookie", new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build(), 0.85F);
    public static final Item GLOW_BERRY_COOKIE = registerFood("glow_berry_cookie", new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build(), 0.85F);
    public static final Item MELON_POPSICLE = registerFood("melon_popsicle", new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).effect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0), 1.0F).usingConvertsTo(Items.STICK).build(), 0.0F);
    public static final Item MILK_BOWL = registerItem("milk_bowl", new MilkBowlItem(new Item.Properties()));
    public static final Item RICE_BOWL = registerItem("rice_bowl", new Item(new Item.Properties().craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item COOKED_RICE = registerItem("cooked_rice", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).usingConvertsTo(Items.BOWL).build()).craftRemainder(Items.BOWL).stacksTo(16)));
    public static final Item MILK_BOTTLE = registerItem("milk_bottle", new MilkBottleItem(new Item.Properties()));
    public static final Item SPLASH_MILK_BOTTLE = registerItem("splash_milk_bottle", new SplashMilkBottleItem(new Item.Properties()));
    public static final Item LINGERING_MILK_BOTTLE = registerItem("lingering_milk_bottle", new LingeringMilkBottleItem(new Item.Properties()));
    public static final Item MILK_ARROW = registerItem("milk_arrow", new MilkArrowItem(new Item.Properties()));

    public static final Item COPPER_SWORD = registerSword("copper_sword", ModMaterialTiers.COPPER);
    public static final Item SILVER_SWORD = registerSword("silver_sword", ModMaterialTiers.SILVER);
    public static final Item MITHRIL_SWORD = registerSword("mithril_sword", ModMaterialTiers.MITHRIL);
    public static final Item ADAMANTIUM_SWORD = registerSword("adamantium_sword", ModMaterialTiers.ADAMANTIUM);

    public static final Item FLINT_SHOVEL = registerShovel("flint_shovel", ModMaterialTiers.FLINT);
    public static final Item COPPER_SHOVEL = registerShovel("copper_shovel", ModMaterialTiers.COPPER);
    public static final Item SILVER_SHOVEL = registerShovel("silver_shovel", ModMaterialTiers.SILVER);
    public static final Item MITHRIL_SHOVEL = registerShovel("mithril_shovel", ModMaterialTiers.MITHRIL);
    public static final Item ADAMANTIUM_SHOVEL = registerShovel("adamantium_shovel", ModMaterialTiers.ADAMANTIUM);

    public static final Item COPPER_PICKAXE = registerPickaxe("copper_pickaxe", ModMaterialTiers.COPPER);
    public static final Item SILVER_PICKAXE = registerPickaxe("silver_pickaxe", ModMaterialTiers.SILVER);
    public static final Item MITHRIL_PICKAXE = registerPickaxe("mithril_pickaxe", ModMaterialTiers.MITHRIL);
    public static final Item ADAMANTIUM_PICKAXE = registerPickaxe("adamantium_pickaxe", ModMaterialTiers.ADAMANTIUM);

    public static final Item FLINT_HATCHET = registerAxe("flint_hatchet", ModMaterialTiers.FLINT);
    public static final Item FLINT_AXE = registerAxe("flint_axe", ModMaterialTiers.FLINT);
    public static final Item COPPER_AXE = registerAxe("copper_axe", ModMaterialTiers.COPPER);
    public static final Item SILVER_AXE = registerAxe("silver_axe", ModMaterialTiers.SILVER);
    public static final Item MITHRIL_AXE = registerAxe("mithril_axe", ModMaterialTiers.MITHRIL);
    public static final Item ADAMANTIUM_AXE = registerAxe("adamantium_axe", ModMaterialTiers.ADAMANTIUM);

    public static final Item COPPER_HOE = registerHoe("copper_hoe", ModMaterialTiers.COPPER);
    public static final Item SILVER_HOE = registerHoe("silver_hoe", ModMaterialTiers.SILVER);
    public static final Item MITHRIL_HOE = registerHoe("mithril_hoe", ModMaterialTiers.MITHRIL);
    public static final Item ADAMANTIUM_HOE = registerHoe("adamantium_hoe", ModMaterialTiers.ADAMANTIUM);

    public static final Item COPPER_HAMMER = registerHammer("copper_hammer", ModMaterialTiers.COPPER);
    public static final Item SILVER_HAMMER = registerHammer("silver_hammer", ModMaterialTiers.SILVER);
    public static final Item GOLD_HAMMER = registerHammer("gold_hammer", Tiers.GOLD);
    public static final Item IRON_HAMMER = registerHammer("iron_hammer", Tiers.IRON);
    public static final Item MITHRIL_HAMMER = registerHammer("mithril_hammer", ModMaterialTiers.MITHRIL);
    public static final Item ADAMANTIUM_HAMMER = registerHammer("adamantium_hammer", ModMaterialTiers.ADAMANTIUM);

    public static final Item FLINT_KNIFE = registerDagger("flint_knife", ModMaterialTiers.FLINT);
    public static final Item COPPER_DAGGER = registerDagger("copper_dagger", ModMaterialTiers.COPPER);
    public static final Item SILVER_DAGGER = registerDagger("silver_dagger", ModMaterialTiers.SILVER);
    public static final Item GOLD_DAGGER = registerDagger("gold_dagger", Tiers.GOLD);
    public static final Item IRON_DAGGER = registerDagger("iron_dagger", Tiers.IRON);
    public static final Item MITHRIL_DAGGER = registerDagger("mithril_dagger", ModMaterialTiers.MITHRIL);
    public static final Item ADAMANTIUM_DAGGER = registerDagger("adamantium_dagger", ModMaterialTiers.ADAMANTIUM);

    public static final Item COPPER_HELMET = registerArmor("copper_helmet", ModArmorMaterials.COPPER, ArmorItem.Type.HELMET);
    public static final Item COPPER_CHESTPLATE = registerArmor("copper_chestplate", ModArmorMaterials.COPPER, ArmorItem.Type.CHESTPLATE);
    public static final Item COPPER_LEGGINGS = registerArmor("copper_leggings", ModArmorMaterials.COPPER, ArmorItem.Type.LEGGINGS);
    public static final Item COPPER_BOOTS = registerArmor("copper_boots", ModArmorMaterials.COPPER, ArmorItem.Type.BOOTS);

    public static final Item ANCIENT_METAL_CHAINMAIL_HELMET = registerArmor("ancient_metal_chainmail_helmet", ModArmorMaterials.ANCIENT_METAL_CHAINMAIL, ArmorItem.Type.HELMET);
    public static final Item ANCIENT_METAL_CHAINMAIL_CHESTPLATE = registerArmor("ancient_metal_chainmail_chestplate", ModArmorMaterials.ANCIENT_METAL_CHAINMAIL, ArmorItem.Type.CHESTPLATE);
    public static final Item ANCIENT_METAL_CHAINMAIL_LEGGINGS = registerArmor("ancient_metal_chainmail_leggings", ModArmorMaterials.ANCIENT_METAL_CHAINMAIL, ArmorItem.Type.LEGGINGS);
    public static final Item ANCIENT_METAL_CHAINMAIL_BOOTS = registerArmor("ancient_metal_chainmail_boots", ModArmorMaterials.ANCIENT_METAL_CHAINMAIL, ArmorItem.Type.BOOTS);

    public static final Item MITHRIL_HELMET = registerArmor("mithril_helmet", ModArmorMaterials.MITHRIL, ArmorItem.Type.HELMET);
    public static final Item MITHRIL_CHESTPLATE = registerArmor("mithril_chestplate", ModArmorMaterials.MITHRIL, ArmorItem.Type.CHESTPLATE);
    public static final Item MITHRIL_LEGGINGS = registerArmor("mithril_leggings", ModArmorMaterials.MITHRIL, ArmorItem.Type.LEGGINGS);
    public static final Item MITHRIL_BOOTS = registerArmor("mithril_boots", ModArmorMaterials.MITHRIL, ArmorItem.Type.BOOTS);

    public static final Item COPPER_HORSE_ARMOR = registerHorseArmor("copper_horse_armor", ModArmorMaterials.COPPER, false);
    public static final Item MITHRIL_HORSE_ARMOR = registerHorseArmor("mithril_horse_armor", ModArmorMaterials.MITHRIL, false);
    public static final Item NETHERITE_HORSE_ARMOR = registerHorseArmor("netherite_horse_armor", ModArmorMaterials.NETHERITE, true);
    public static final Item WOLF_ARMOR = registerWolfArmor("wolf_armor", ArmorMaterials.ARMADILLO);

    public static final Item GHOUL_SPAWN_EGG = registerItem("ghoul_spawn_egg", new SpawnEggItem(ModEntities.GHOUL, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item SHADOW_SPAWN_EGG = registerItem("shadow_spawn_egg", new SpawnEggItem(ModEntities.SHADOW, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item WIGHT_SPAWN_EGG = registerItem("wight_spawn_egg", new SpawnEggItem(ModEntities.WIGHT, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item REVENANT_SPAWN_EGG = registerItem("revenant_spawn_egg", new SpawnEggItem(ModEntities.REVENANT, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item INVISIBLE_STALKER_SPAWN_EGG = registerItem("invisible_stalker_spawn_egg", new SpawnEggItem(ModEntities.INVISIBLE_STALKER, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item LONGDEAD_SPAWN_EGG = registerItem("longdead_spawn_egg", new SpawnEggItem(ModEntities.LONGDEAD, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item BONE_LORD_SPAWN_EGG = registerItem("bone_lord_spawn_egg", new SpawnEggItem(ModEntities.BONE_LORD, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item WOOD_SPIDER_SPAWN_EGG = registerItem("wood_spider_spawn_egg", new SpawnEggItem(ModEntities.WOOD_SPIDER, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item BLACK_SLIME_SPAWN_EGG = registerItem("black_slime_spawn_egg", new SpawnEggItem(ModEntities.BLACK_SLIME, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item STONE_ELEMENTAL_SPAWN_EGG = registerItem("stone_elemental_spawn_egg", new SpawnEggItem(ModEntities.STONE_ELEMENTAL, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item OBSIDIAN_ELEMENTAL_SPAWN_EGG = registerItem("obsidian_elemental_spawn_egg", new SpawnEggItem(ModEntities.OBSIDIAN_ELEMENTAL, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item NETHERRACK_ELEMENTAL_SPAWN_EGG = registerItem("netherrack_elemental_spawn_egg", new SpawnEggItem(ModEntities.NETHERRACK_ELEMENTAL, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Item END_ROCK_ELEMENTAL_SPAWN_EGG = registerItem("end_rock_elemental_spawn_egg", new SpawnEggItem(ModEntities.END_ROCK_ELEMENTAL, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));

    public static void initialize() {
        Matamoros.LOGGER.info("Registered items");
    }

    private static Item registerSword(String name, Tier tier) {
        return registerItem(name, new ModSwordItem(tier, new Item.Properties().attributes(SwordItem.createAttributes(tier, 0, 0))));
    }

    private static Item registerPickaxe(String name, Tier tier) {
        return registerItem(name, new ModPickaxeItem(tier, new Item.Properties().attributes(PickaxeItem.createAttributes(tier, 0, 0))));
    }

    private static Item registerAxe(String name, Tier tier) {
        return registerItem(name, new ModAxeItem(tier, new Item.Properties().attributes(AxeItem.createAttributes(tier, 0, 0))));
    }

    private static Item registerShovel(String name, Tier tier) {
        return registerItem(name, new ModShovelItem(tier, new Item.Properties().attributes(ShovelItem.createAttributes(tier, 0, 0))));
    }

    private static Item registerHoe(String name, Tier tier) {
        return registerItem(name, new ModHoeItem(tier, new Item.Properties().attributes(HoeItem.createAttributes(tier, 0, 0))));
    }

    private static Item registerHammer(String name, Tier tier) {
        return registerItem(name, new HammerItem(tier, new Item.Properties().attributes(PickaxeItem.createAttributes(tier, 0, 0))));
    }

    private static Item registerDagger(String name, Tier tier) {
        return registerItem(name, new DaggerItem(tier, new Item.Properties().attributes(SwordItem.createAttributes(tier, 0, 0))));
    }

    private static Item registerArmor(String name, Holder<ArmorMaterial> material, ArmorItem.Type type) {
        return registerItem(name, new ModArmorItem(material, type, new Item.Properties().durability(type.getDurability(1))));
    }

    private static Item registerHorseArmor(String name, Holder<ArmorMaterial> material, boolean fireResistant) {
        Item.Properties properties = new Item.Properties().stacksTo(1);
        if (fireResistant) {
            properties.fireResistant();
        }
        return registerItem(name, new AnimalArmorItem(material, AnimalArmorItem.BodyType.EQUESTRIAN, false, properties));
    }

    private static Item registerWolfArmor(String name, Holder<ArmorMaterial> material) {
        Item item = registerItem(name, new AnimalArmorItem(material, AnimalArmorItem.BodyType.CANINE, true, new Item.Properties().stacksTo(1)));
        CauldronInteraction.WATER.map().put(item, CauldronInteraction.DYED_ITEM);
        return item;
    }
    
    private static Item registerFood(String name, FoodProperties foodProperties, float compostChance) {
        Item item = registerItem(name, new Item(new Item.Properties().food(foodProperties)));
        if (compostChance > 0) {
            ComposterBlock.COMPOSTABLES.put(item, compostChance);
        }
        return item;
    }

    private static Item registerCrop(String name, Item item, float compostChance) {
        Item registered = registerItem(name, item);
        ComposterBlock.COMPOSTABLES.put(registered, compostChance);
        return registered;
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Matamoros.id(name), item);
    }
}
