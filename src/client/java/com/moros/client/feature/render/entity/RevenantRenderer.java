package com.moros.client.feature.render.entity;

import com.moros.Matamoros;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import org.jetbrains.annotations.NotNull;

public class RevenantRenderer extends ZombieRenderer {
    private static final ResourceLocation TEXTURE = Matamoros.id("textures/entity/revenant.png");

    public RevenantRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new RevenantEyesLayer(this));
    }

    @Override @NotNull
    public ResourceLocation getTextureLocation(Zombie entity) {
        return TEXTURE;
    }

    private static final class RevenantEyesLayer extends EyesLayer<Zombie, ZombieModel<Zombie>> {
        private static final RenderType EYES = RenderType.eyes(Matamoros.id("textures/entity/revenant_glow.png"));

        private RevenantEyesLayer(RenderLayerParent<Zombie, ZombieModel<Zombie>> parent) {
            super(parent);
        }

        @Override @NotNull
        public RenderType renderType() {
            return EYES;
        }
    }
}
