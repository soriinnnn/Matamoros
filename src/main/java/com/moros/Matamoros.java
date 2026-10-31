package com.moros;

import com.moros.milk.dispenser.MilkDispenserBehaviors;
import com.moros.config.ModConfig;
import com.moros.core.network.ModPackets;
import com.moros.core.recipe.ModBrewingRecipes;
import com.moros.core.registry.ModDataComponents;
import com.moros.core.registry.block.ModBlocks;
import com.moros.core.registry.entity.ModEntities;
import com.moros.core.registry.item.CustomItemAttributes;
import com.moros.core.registry.item.CustomItemDurability;
import com.moros.core.registry.item.ModItems;
import com.moros.equipment.material.ModArmorMaterials;
import com.moros.equipment.material.ModMaterialTiers;
import com.moros.core.registry.particle.ModParticles;
import com.moros.core.registry.tab.ModCreativeTabs;
import com.moros.core.registry.tab.VanillaCreativeTabs;
import com.moros.animal.attribute.AnimalAttributeHandler;
import com.moros.animal.health.AnimalHealthHandler;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Matamoros implements ModInitializer {
	public static final String MOD_ID = "matamoros";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing {}...", MOD_ID);
		ModConfig.load();
		ModDataComponents.initialize();
		ModPackets.initialize();
		ModBlocks.initialize();
		ModMaterialTiers.initialize();
		ModArmorMaterials.initialize();
		ModParticles.initialize();
		ModEntities.initialize();
		ModItems.initialize();
		CustomItemDurability.initialize();
		CustomItemAttributes.initialize();
		AnimalAttributeHandler.initialize();
		AnimalHealthHandler.initialize();
		ModBrewingRecipes.initialize();
		MilkDispenserBehaviors.initialize();
		ModCreativeTabs.initialize();
		VanillaCreativeTabs.initialize();
		LOGGER.info("{} initialized successfully!", MOD_ID);
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
