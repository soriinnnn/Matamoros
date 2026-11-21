package com.moros.client;

import com.moros.feature.entity.animal.health.AnimalHealthAccess;
import com.moros.client.renderer.entity.MilkArrowRenderer;
import com.moros.client.renderer.block.TieredEnchantingTableBlockEntityRenderer;
import com.moros.client.renderer.entity.BlackSlimeRenderer;
import com.moros.client.renderer.entity.BoneLordRenderer;
import com.moros.client.renderer.entity.EarthElementalRenderer;
import com.moros.client.renderer.entity.GhoulRenderer;
import com.moros.client.renderer.entity.InvisibleStalkerRenderer;
import com.moros.client.renderer.entity.LongdeadRenderer;
import com.moros.client.renderer.entity.RevenantRenderer;
import com.moros.client.renderer.entity.ShadowRenderer;
import com.moros.client.renderer.entity.WightRenderer;
import com.moros.client.renderer.entity.WoodSpiderRenderer;
import com.moros.client.screen.TieredEnchantmentScreen;
import com.moros.foundation.registry.ModBlocks;
import com.moros.foundation.registry.ModBlockEntities;
import com.moros.foundation.registry.ModEntities;
import com.moros.foundation.registry.ModItems;
import com.moros.foundation.registry.ModMenus;
import com.moros.foundation.network.IllnessSyncPayload;
import com.moros.foundation.network.GlobalDeathSoundPayload;
import com.moros.foundation.network.SyncMoonPhasePayload;
import com.moros.client.sound.DeathSoundPlayer;
import com.moros.client.input.AutoMiningHandler;
import com.moros.client.world.UnderworldDimensionEffects;
import com.moros.client.world.moon.MoonRendererHelper;
import com.moros.client.world.portal.PortalOverlayState;
import com.moros.foundation.registry.ModParticles;
import com.moros.feature.equipment.quality.ItemQuality;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.particle.SplashParticle;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.DyedItemColor;

public class Matamoros implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        registerTooltips();
        registerItemColors();
        registerRenderLayers();
        registerEntityRenderers();
        registerBlockEntityRenderers();
        registerScreens();
        registerParticles();
        registerPacketReceivers();
        registerDimensionEffects();
        PortalOverlayState.initialize();
        AutoMiningHandler.initialize();
        com.moros.Matamoros.LOGGER.info("Initialized client");
    }
    
    private static void registerDimensionEffects() {
        DimensionRenderingRegistry.registerDimensionEffects(com.moros.Matamoros.id("underworld"), new UnderworldDimensionEffects());
    }

    private static void registerRenderLayers() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BLUE_BERRY_BUSH, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.ONION, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TOMATO, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CABBAGE, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.RICE, RenderType.cutout());
    }
    
    private static void registerTooltips() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (ItemQuality.isQualifiable(stack)) {
                ItemQuality quality = ItemQuality.getQuality(stack);
                lines.add(Math.min(1, lines.size()), quality.getDisplayName());
            }
        });
    }

    private static void registerItemColors() {
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> 
            tintIndex == 1 ? DyedItemColor.getOrDefault(stack, 0) : -1, 
            ModItems.WOLF_ARMOR
        );
    }

    private static void registerEntityRenderers() {
        EntityRendererRegistry.register(ModEntities.THROWN_MILK_BOTTLE, ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntities.MILK_AREA_EFFECT_CLOUD, NoopRenderer::new);
        EntityRendererRegistry.register(ModEntities.MILK_ARROW, MilkArrowRenderer::new);
        EntityRendererRegistry.register(ModEntities.GHOUL, GhoulRenderer::new);
        EntityRendererRegistry.register(ModEntities.SHADOW, ShadowRenderer::new);
        EntityRendererRegistry.register(ModEntities.WIGHT, WightRenderer::new);
        EntityRendererRegistry.register(ModEntities.REVENANT, RevenantRenderer::new);
        EntityRendererRegistry.register(ModEntities.INVISIBLE_STALKER, InvisibleStalkerRenderer::new);
        EntityRendererRegistry.register(ModEntities.LONGDEAD, LongdeadRenderer::new);
        EntityRendererRegistry.register(ModEntities.BONE_LORD, BoneLordRenderer::new);
        EntityRendererRegistry.register(ModEntities.WOOD_SPIDER, WoodSpiderRenderer::new);
        EntityRendererRegistry.register(ModEntities.BLACK_SLIME, BlackSlimeRenderer::new);
        EntityRendererRegistry.register(ModEntities.STONE_ELEMENTAL, context -> new EarthElementalRenderer<>(context, "stone_elemental"));
        EntityRendererRegistry.register(ModEntities.OBSIDIAN_ELEMENTAL, context -> new EarthElementalRenderer<>(context, "obsidian_elemental"));
        EntityRendererRegistry.register(ModEntities.NETHERRACK_ELEMENTAL, context -> new EarthElementalRenderer<>(context, "netherrack_elemental"));
        EntityRendererRegistry.register(ModEntities.END_ROCK_ELEMENTAL, context -> new EarthElementalRenderer<>(context, "end_rock_elemental"));
    }

    private static void registerBlockEntityRenderers() {
        BlockEntityRenderers.register(ModBlockEntities.TIERED_ENCHANTING_TABLE, TieredEnchantingTableBlockEntityRenderer::new);
    }

    private static void registerScreens() {
        MenuScreens.register(ModMenus.TIERED_ENCHANTMENT, TieredEnchantmentScreen::new);
    }

    private static void registerParticles() {
        ParticleFactoryRegistry.getInstance().register(ModParticles.MILK_SPLASH, SplashParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.MILK_EFFECT, SpellParticle.Provider::new);
    }

    private static void registerPacketReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(IllnessSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ClientLevel level = context.client().level;
                if (level == null) {
                    return;
                }
                Entity entity = level.getEntity(payload.entityId());
                if (entity instanceof AnimalHealthAccess access) {
                    access.matamoros$setIll(payload.isIll());
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(GlobalDeathSoundPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                DeathSoundPlayer.play(payload.soundType(), context.client().getSoundManager());
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(SyncMoonPhasePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                MoonRendererHelper.setMoonPhase(payload.phase());
            });
        });
    }
}
