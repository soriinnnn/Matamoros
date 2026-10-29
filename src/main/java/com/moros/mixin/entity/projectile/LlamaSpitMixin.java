package com.moros.mixin.entity.projectile;

import com.moros.core.config.ModConfig;
import net.minecraft.world.entity.projectile.LlamaSpit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(LlamaSpit.class)
public abstract class LlamaSpitMixin {
    @ModifyConstant(method = "onHitEntity", constant = @Constant(floatValue = 1.0F))
    private float matamoros$onHitEntity(float constant) {
        return ModConfig.get().animals.stats.llamaSpitDamage;
    }
}
