package com.moros.client.feature.render.entity;

import com.moros.Matamoros;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Slime;
import org.jetbrains.annotations.NotNull;

public class BlackSlimeRenderer extends SlimeRenderer {
    private static final ResourceLocation TEXTURE = Matamoros.id("textures/entity/black_slime.png");

    public BlackSlimeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override @NotNull
    public ResourceLocation getTextureLocation(Slime entity) {
        return TEXTURE;
    }
}
