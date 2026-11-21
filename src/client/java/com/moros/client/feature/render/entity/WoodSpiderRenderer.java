package com.moros.client.feature.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.moros.Matamoros;
import com.moros.feature.entity.monster.arthropod.WoodSpider;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class WoodSpiderRenderer extends SpiderRenderer<WoodSpider> {
    private static final ResourceLocation TEXTURE = Matamoros.id("textures/entity/wood_spider.png");
    private static final float SCALE = 0.7F;

    public WoodSpiderRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.CAVE_SPIDER);
        this.shadowRadius *= SCALE;
    }

    @Override
    protected void scale(WoodSpider entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override @NotNull
    public ResourceLocation getTextureLocation(WoodSpider entity) {
        return TEXTURE;
    }
}
