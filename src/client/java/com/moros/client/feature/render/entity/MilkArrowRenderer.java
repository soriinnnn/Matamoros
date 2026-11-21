package com.moros.client.feature.render.entity;

import com.moros.feature.farming.milk.projectile.MilkArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class MilkArrowRenderer extends ArrowRenderer<MilkArrow> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/tipped_arrow.png");

    public MilkArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override @NotNull
    public ResourceLocation getTextureLocation(MilkArrow arrow) {
        return TEXTURE;
    }
}
