package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.PolarBear;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PolarBear.class)
public abstract class PolarBearMixin {
    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void matamoros$createAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue()
            .add(Attributes.MAX_HEALTH, ModConfig.get().animals.stats.polarBearHealth)
            .add(Attributes.ATTACK_DAMAGE, ModConfig.get().animals.stats.polarBearAttackDamage)
            .add(Attributes.KNOCKBACK_RESISTANCE, ModConfig.get().animals.stats.polarBearKnockbackResistance));
    }
}
