package com.moros;

import com.moros.anvil.interaction.AnvilInteractionHandler;
import com.moros.milk.dispenser.MilkDispenserBehaviors;
import com.moros.config.ModConfig;
import com.moros.core.network.ModPackets;
import com.moros.core.recipe.ModBrewingRecipes;
import com.moros.core.recipe.ModRecipes;
import com.moros.core.ModDataComponents;
import com.moros.core.block.ModBlockEntities;
import com.moros.core.block.ModBlocks;
import com.moros.core.effect.ModEffects;
import com.moros.core.effect.ModPotions;
import com.moros.core.entity.ModEntities;
import com.moros.core.entity.ModEntitySpawns;
import com.moros.core.sound.ModSounds;
import com.moros.core.item.CustomItemAttributes;
import com.moros.core.item.CustomItemDurability;
import com.moros.core.item.CustomItemFood;
import com.moros.core.item.CustomItemStackSize;
import com.moros.core.item.ModItems;
import com.moros.core.menu.ModMenus;
import com.moros.equipment.item.ClockInteractionHandler;
import com.moros.equipment.item.CompassInteractionHandler;
import com.moros.equipment.material.ModArmorMaterials;
import com.moros.equipment.material.ModMaterialTiers;
import com.moros.core.particle.ModParticles;
import com.moros.core.tab.ModCreativeTabs;
import com.moros.core.tab.VanillaCreativeTabs;
import com.moros.animal.attribute.AnimalAttributeHandler;
import com.moros.animal.health.AnimalHealthHandler;
import com.moros.monster.util.MonsterAttributeHandler;
import com.moros.monster.util.ZombieBehaviorHandler;
import com.moros.core.world.loot.ModLootHandler;
import com.moros.agriculture.crop.CropHarvestHandler;
import com.moros.core.world.worldgen.ModFeatures;
import com.moros.core.world.worldgen.ModWorldGen;
import com.moros.core.trade.ModTradeHandler;
import com.moros.player.survival.PlayerJoinHandler;
import com.moros.player.survival.PlayerJoinPenaltyHandler;
import com.moros.player.death.PlayerDeathHandler;
import com.moros.player.death.PlayerDeathScoreboardHandler;
import com.moros.core.command.DeathsCommand;
import com.moros.world.moon.MoonEventHandler;
import com.moros.world.weather.WeatherHazardHandler;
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
