package com.moros.client.feature.render;

import com.moros.client.feature.render.block.TieredEnchantingTableBlockEntityRenderer;
import com.moros.client.feature.render.entity.BlackSlimeRenderer;
import com.moros.client.feature.render.entity.BoneLordRenderer;
import com.moros.client.feature.render.entity.EarthElementalRenderer;
import com.moros.client.feature.render.entity.GhoulRenderer;
import com.moros.client.feature.render.entity.InvisibleStalkerRenderer;
import com.moros.client.feature.render.entity.LongdeadRenderer;
import com.moros.client.feature.render.entity.MilkArrowRenderer;
import com.moros.client.feature.render.entity.RevenantRenderer;
import com.moros.client.feature.render.entity.ShadowRenderer;
import com.moros.client.feature.render.entity.WightRenderer;
import com.moros.client.feature.render.entity.WoodSpiderRenderer;
import com.moros.core.registry.ModBlockEntities;
import com.moros.core.registry.ModBlocks;
import com.moros.core.registry.ModEntities;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public final class ModRenderers {
    private ModRenderers() {}

    public static void initialize() {
        registerRenderLayers();
        registerEntityRenderers();
        registerBlockEntityRenderers();
    }

    private static void registerRenderLayers() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BLUE_BERRY_BUSH, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.ONION, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TOMATO, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CABBAGE, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.RICE, RenderType.cutout());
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
}
