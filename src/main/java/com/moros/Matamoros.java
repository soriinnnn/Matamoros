package com.moros;

import com.moros.feature.workstation.anvil.interaction.AnvilInteractionHandler;
import com.moros.feature.farming.milk.dispenser.MilkDispenserBehaviors;
import com.moros.config.ModConfig;
import com.moros.core.network.ModPackets;
import com.moros.core.registry.ModBrewingRecipes;
import com.moros.core.registry.ModRecipes;
import com.moros.core.registry.ModDataComponents;
import com.moros.core.registry.ModBlockEntities;
import com.moros.core.registry.ModBlocks;
import com.moros.core.registry.ModEffects;
import com.moros.core.registry.ModPotions;
import com.moros.core.registry.ModEntities;
import com.moros.core.registry.ModEntitySpawns;
import com.moros.core.registry.ModSounds;
import com.moros.feature.equipment.property.CustomItemAttributes;
import com.moros.feature.equipment.property.CustomItemDurability;
import com.moros.feature.equipment.property.CustomItemFood;
import com.moros.feature.equipment.property.CustomItemStackSize;
import com.moros.core.registry.ModItems;
import com.moros.core.registry.ModMenus;
import com.moros.feature.equipment.item.ClockInteractionHandler;
import com.moros.feature.equipment.item.CompassInteractionHandler;
import com.moros.feature.equipment.material.ModArmorMaterials;
import com.moros.feature.equipment.material.ModMaterialTiers;
import com.moros.core.registry.ModParticles;
import com.moros.core.registry.ModCreativeTabs;
import com.moros.core.registry.VanillaCreativeTabs;
import com.moros.feature.entity.animal.attribute.AnimalAttributeHandler;
import com.moros.feature.entity.animal.health.AnimalHealthHandler;
import com.moros.feature.entity.monster.util.MonsterAttributeHandler;
import com.moros.feature.entity.monster.util.ZombieBehaviorHandler;
import com.moros.feature.world.loot.ModLootHandler;
import com.moros.feature.farming.crop.crop.CropHarvestHandler;
import com.moros.feature.world.worldgen.ModFeatures;
import com.moros.feature.world.worldgen.ModWorldGen;
import com.moros.feature.entity.villager.ModTradeHandler;
import com.moros.feature.player.survival.PlayerJoinHandler;
import com.moros.feature.player.survival.PlayerJoinPenaltyHandler;
import com.moros.feature.player.death.PlayerDeathHandler;
import com.moros.feature.player.death.PlayerDeathScoreboardHandler;
import com.moros.feature.player.command.DeathsCommand;
import com.moros.feature.world.moon.MoonEventHandler;
import com.moros.feature.world.weather.WeatherHazardHandler;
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
		ModBlockEntities.initialize();
		ModMenus.initialize();
		ModMaterialTiers.initialize();
		ModArmorMaterials.initialize();
		ModParticles.initialize();
		ModSounds.initialize();
		ModEffects.initialize();
		ModPotions.initialize();
		ModEntities.initialize();
		ModEntitySpawns.initialize();
		ModItems.initialize();
		CustomItemDurability.initialize();
		CustomItemAttributes.initialize();
		CustomItemFood.initialize();
		CustomItemStackSize.initialize();
		AnimalAttributeHandler.initialize();
		AnimalHealthHandler.initialize();
		MonsterAttributeHandler.initialize();
		ZombieBehaviorHandler.initialize();
		ModBrewingRecipes.initialize();
		ModRecipes.initialize();
		MilkDispenserBehaviors.initialize();
		AnvilInteractionHandler.initialize();
		CompassInteractionHandler.initialize();
		ClockInteractionHandler.initialize();
		CropHarvestHandler.initialize();
		ModTradeHandler.initialize();
		ModCreativeTabs.initialize();
		VanillaCreativeTabs.initialize();
		ModFeatures.initialize();
		ModWorldGen.initialize();
		ModLootHandler.initialize();
		PlayerJoinHandler.initialize();
		PlayerJoinPenaltyHandler.initialize();
		PlayerDeathHandler.initialize();
		PlayerDeathScoreboardHandler.initialize();
		DeathsCommand.initialize();
		MoonEventHandler.initialize();
		WeatherHazardHandler.initialize();
		LOGGER.info("{} initialized successfully!", MOD_ID);
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
