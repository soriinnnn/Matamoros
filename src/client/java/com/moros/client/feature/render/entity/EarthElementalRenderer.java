package com.moros.client.feature.render.entity;

import com.moros.Matamoros;
import com.moros.feature.entity.monster.elemental.AbstractEarthElemental;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class EarthElementalRenderer<T extends AbstractEarthElemental> extends HumanoidMobRenderer<T, EarthElementalRenderer.EarthElementalModel<T>> {
    private final ResourceLocation texture;

    public EarthElementalRenderer(EntityRendererProvider.Context context, String textureName) {
        super(context, new EarthElementalModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        this.texture = Matamoros.id("textures/entity/" + textureName + ".png");
        this.addLayer(new EarthElementalEyesLayer<>(this));
    }

    @Override @NotNull
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }

    public static final class EarthElementalModel<T extends AbstractEarthElemental> extends HumanoidModel<T> {
        public EarthElementalModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, entity.isAggressive(), this.attackTime, ageInTicks);
        }
    }

    private static final class EarthElementalEyesLayer<T extends AbstractEarthElemental> extends EyesLayer<T, EarthElementalModel<T>> {
        private static final RenderType EYES = RenderType.eyes(Matamoros.id("textures/entity/earth_elemental_glow.png"));

        private EarthElementalEyesLayer(RenderLayerParent<T, EarthElementalModel<T>> parent) {
            super(parent);
        }

        @Override @NotNull
        public RenderType renderType() {
            return EYES;
        }
    }
}
