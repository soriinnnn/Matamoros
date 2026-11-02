package com.moros.mixin.entity;

import com.moros.config.ModConfig;
import com.moros.equipment.durability.ArmorDecayHandler;
import com.moros.mining.requirement.ToolRequirementHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void matamoros$getDestroySpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        Player player = (Player) (Object) this;
        if (player.isCreative()) {
            return;
        }
        float speed = cir.getReturnValue();
        if (speed <= 0.0F) {
            return;
        }
        
        float globalMultiplier = ModConfig.get().tools.mining.globalMiningSpeedMultiplier;
        int xpLevelBonus = Math.min(player.experienceLevel, ModConfig.get().tools.mining.maxExperienceLevelForBonus);
        float xpMultiplier = 1.0F + (xpLevelBonus * ModConfig.get().tools.mining.experienceSpeedMultiplierPerLevel);
        
        speed *= (globalMultiplier * xpMultiplier);
        if (!ToolRequirementHandler.canHarvest(player.getMainHandItem(), state)) {
            float incorrectMultiplier = ModConfig.get().tools.mining.incorrectHarvestSpeedMultiplier;
            speed *= incorrectMultiplier;
        }
        cir.setReturnValue(speed);
    }

    @Inject(method = "hasCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
    private void matamoros$hasCorrectToolForDrops(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (!ToolRequirementHandler.canHarvest(player.getMainHandItem(), state)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "hurtArmor", at = @At("HEAD"), cancellable = true)
    private void matamoros$hurtArmor(DamageSource damageSource, float damageAmount, CallbackInfo ci) {
        ArmorDecayHandler.hurtArmor((Player) (Object) this, damageSource, damageAmount);
        ci.cancel();
    }
}
