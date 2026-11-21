package com.moros.client.feature.render.entity;

import com.moros.Matamoros;
import com.moros.feature.entity.monster.undead.BoneLord;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class BoneLordRenderer extends SkeletonRenderer<BoneLord> {
    private static final ResourceLocation TEXTURE = Matamoros.id("textures/entity/bone_lord.png");

    public BoneLordRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new BoneLordEyesLayer(this));
    }

    @Override @NotNull
    public ResourceLocation getTextureLocation(BoneLord entity) {
        return TEXTURE;
    }

    private static final class BoneLordEyesLayer extends EyesLayer<BoneLord, SkeletonModel<BoneLord>> {
        private static final RenderType EYES = RenderType.eyes(Matamoros.id("textures/entity/bone_lord_glow.png"));

        private BoneLordEyesLayer(RenderLayerParent<BoneLord, SkeletonModel<BoneLord>> parent) {
            super(parent);
        }

        @Override @NotNull
        public RenderType renderType() {
            return EYES;
        }
    }
}
