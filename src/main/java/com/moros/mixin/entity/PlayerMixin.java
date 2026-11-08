package com.moros.mixin.entity;

import com.mojang.authlib.GameProfile;
import com.moros.equipment.combat.ExperienceDamageHandler;
import com.moros.equipment.durability.ArmorDecayHandler;
import com.moros.equipment.reach.PlayerReachHandler;
import com.moros.mining.requirement.ToolRequirementHandler;
import com.moros.mining.speed.MiningSpeedHandler;
import com.moros.player.attribute.FoodDataOwnerAccess;
import com.moros.player.attribute.PlayerAttributeHandler;
import com.moros.player.survival.PlayerRegenHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Unique
    private int matamoros$lastExperienceLevel = -1;

    @Unique
    private int matamoros$naturalRegenTimer = 0;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void matamoros$initPlayer(Level level, BlockPos pos, float yRot, GameProfile gameProfile, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.getFoodData() instanceof FoodDataOwnerAccess access) {
            access.matamoros$setPlayer(player);
        }
        PlayerAttributeHandler.updateMaxHealth(player);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void matamoros$tick(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.experienceLevel != this.matamoros$lastExperienceLevel) {
            this.matamoros$lastExperienceLevel = player.experienceLevel;
            PlayerAttributeHandler.updateMaxHealth(player);
        }
        this.matamoros$naturalRegenTimer = PlayerRegenHandler.tick(player, this.matamoros$naturalRegenTimer);
    }

    @Inject(method = "entityInteractionRange", at = @At("HEAD"), cancellable = true)
    private void matamoros$getEntityInteractionRange(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(PlayerReachHandler.getEntityInteractionRange((Player) (Object) this));
    }

    @Inject(method = "blockInteractionRange", at = @At("HEAD"), cancellable = true)
    private void matamoros$getBlockInteractionRange(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(PlayerReachHandler.getBlockInteractionRange((Player) (Object) this));
    }
    
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void matamoros$getDestroySpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(MiningSpeedHandler.calculateSpeed((Player) (Object) this, state, cir.getReturnValue()));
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

    @ModifyVariable(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getWeaponItem()Lnet/minecraft/world/item/ItemStack;"), ordinal = 0)
    private float matamoros$attack(float damage) {
        return ExperienceDamageHandler.applyDamageBonus((Player) (Object) this, damage);
    }
}
