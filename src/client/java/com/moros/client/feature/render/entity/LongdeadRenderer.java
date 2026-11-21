package com.moros.client.feature.render.entity;

import com.moros.Matamoros;
import com.moros.feature.entity.monster.undead.Longdead;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class LongdeadRenderer extends SkeletonRenderer<Longdead> {
    private static final ResourceLocation TEXTURE = Matamoros.id("textures/entity/longdead.png");

    public LongdeadRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override @NotNull
    public ResourceLocation getTextureLocation(Longdead entity) {
        return TEXTURE;
    }
}
