package com.moros.core.registry.material;

import com.moros.Matamoros;
import com.moros.core.registry.item.ModItems;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public final class ModArmorMaterials {
    private ModArmorMaterials() {}

    public static final Holder<ArmorMaterial> COPPER = register(
        "copper", 
        makeDefense(2, 4, 3, 1, 4), 
        8, 
        SoundEvents.ARMOR_EQUIP_IRON, 
        0.0F, 
        0.0F, 
        () -> Ingredient.of(Items.COPPER_INGOT)
    );

    public static final Holder<ArmorMaterial> ANCIENT_METAL_CHAINMAIL = register(
        "ancient_metal_chainmail", 
        makeDefense(2, 5, 4, 1, 0), 
        12, 
        SoundEvents.ARMOR_EQUIP_CHAIN, 
        0.0F, 
        0.0F, 
        () -> Ingredient.of(ModItems.ANCIENT_METAL_INGOT)
    );

    public static final Holder<ArmorMaterial> MITHRIL = register(
        "mithril", 
        makeDefense(3, 8, 6, 3, 11), 
        10, 
        SoundEvents.ARMOR_EQUIP_DIAMOND, 
        2.0F, 
        0.0F, 
        () -> Ingredient.of(ModItems.MITHRIL_INGOT)
    );

    public static final Holder<ArmorMaterial> NETHERITE = register(
        "netherite", 
        makeDefense(3, 8, 6, 3, 20), 
        15, 
        SoundEvents.ARMOR_EQUIP_NETHERITE, 
        3.0F, 
        0.1F, 
        () -> Ingredient.of(Items.NETHERITE_INGOT)
    );
    
    public static void initialize() {
        Matamoros.LOGGER.info("Registered armor materials");
    }

    private static Map<ArmorItem.Type, Integer> makeDefense(int helmet, int chestplate, int leggings, int boots, int body) {
        EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.HELMET, helmet);
        map.put(ArmorItem.Type.CHESTPLATE, chestplate);
        map.put(ArmorItem.Type.LEGGINGS, leggings);
        map.put(ArmorItem.Type.BOOTS, boots);
        map.put(ArmorItem.Type.BODY, body);
        return map;
    }

    private static Holder<ArmorMaterial> register(String name, Map<ArmorItem.Type, Integer> defense, int enchantmentValue, Holder<SoundEvent> equipSound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Matamoros.MOD_ID, name);
        List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(id));
        ArmorMaterial material = new ArmorMaterial(defense, enchantmentValue, equipSound, repairIngredient, layers, toughness, knockbackResistance);
        return Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, id, material);
    }
}
