package com.moros.mixin.entity;

import com.moros.core.world.WorldDeathData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void matamoros$updateArmor(CallbackInfo ci) {
        EnderDragon dragon = (EnderDragon) (Object) this;
        if (!dragon.level().isClientSide() && dragon.level() instanceof ServerLevel serverLevel) {
            AttributeInstance armor = dragon.getAttribute(Attributes.ARMOR);
            if (armor != null) {
                int targetArmor = WorldDeathData.get(serverLevel).getDragonArmor();
                if (armor.getBaseValue() != targetArmor) {
                    armor.setBaseValue(targetArmor);
                }
            }
        }
    }
}
