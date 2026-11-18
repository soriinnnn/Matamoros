package com.moros.mixin.entity.monster;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Zombie.class)
public abstract class ZombieMixin {
    @Unique
    private static final int DROWNED_AIR_DRAIN_TICKS = 90;
    @Unique
    private static final int MIN_AIR_SUPPLY = -20;

    @Inject(method = "doHurtTarget", at = @At("RETURN"))
    private void matamoros$doHurtTarget$drainAir(Entity target, CallbackInfoReturnable<Boolean> cir) {
        Zombie zombie = (Zombie) (Object) this;
        if (!(target instanceof Player player) || zombie.getType() != EntityType.DROWNED || !cir.getReturnValue()) {
            return;
        }
        if (player.isCreative() || !player.isEyeInFluid(FluidTags.WATER) || MobEffectUtil.hasWaterBreathing(player)) {
            return;
        }
        player.setAirSupply(Math.clamp(player.getAirSupply() - DROWNED_AIR_DRAIN_TICKS, MIN_AIR_SUPPLY, player.getMaxAirSupply()));
    }
}
