package com.moros.client.mixin.renderer;

import com.moros.Matamoros;
import com.moros.feature.entity.animal.health.AnimalHealthAccess;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Pig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PigRenderer.class)
public abstract class PigRendererMixin {
    @Unique
    private static final ResourceLocation MATAMOROS$ILLNESS_TEXTURE = Matamoros.id("textures/entity/illness/pig.png");

    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Pig;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void matamoros$getTextureLocation(Pig pig, CallbackInfoReturnable<ResourceLocation> cir) {
        if (pig instanceof AnimalHealthAccess access && access.matamoros$isIll()) {
            cir.setReturnValue(MATAMOROS$ILLNESS_TEXTURE);
        }
    }
}
