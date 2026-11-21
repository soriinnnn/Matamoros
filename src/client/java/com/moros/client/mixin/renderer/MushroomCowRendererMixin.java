package com.moros.client.mixin.renderer;

import com.moros.Matamoros;
import com.moros.feature.entity.animal.health.AnimalHealthAccess;
import net.minecraft.client.renderer.entity.MushroomCowRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.MushroomCow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MushroomCowRenderer.class)
public abstract class MushroomCowRendererMixin {
    @Unique
    private static final ResourceLocation MATAMOROS$RED_ILLNESS_TEXTURE = Matamoros.id("textures/entity/illness/red_mooshroom.png");

    @Unique
    private static final ResourceLocation MATAMOROS$BROWN_ILLNESS_TEXTURE = Matamoros.id("textures/entity/illness/brown_mooshroom.png");

    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/MushroomCow;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void matamoros$getTextureLocation(MushroomCow mushroomCow, CallbackInfoReturnable<ResourceLocation> cir) {
        if (mushroomCow instanceof AnimalHealthAccess access && access.matamoros$isIll()) {
            cir.setReturnValue(mushroomCow.getVariant() == MushroomCow.MushroomType.BROWN ? MATAMOROS$BROWN_ILLNESS_TEXTURE : MATAMOROS$RED_ILLNESS_TEXTURE);
        }
    }
}
