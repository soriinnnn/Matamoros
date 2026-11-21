package com.moros.mixin.entity.monster;

import com.moros.Matamoros;
import com.moros.config.ModConfig;
import com.moros.feature.player.death.WorldDeathData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderMan.class)
public abstract class EnderManMixin extends Monster implements NeutralMob {
    @Unique
    private static final int WATER_CALM_TICKS = 200;

    @Unique
    private static final ResourceLocation ATTACK_SPEED_BONUS_ID = Matamoros.id("enderman_attack_speed_bonus");

    @Unique
    private static final AttributeModifier ATTACK_SPEED_BONUS = new AttributeModifier(ATTACK_SPEED_BONUS_ID, 0.10, AttributeModifier.Operation.ADD_VALUE);

    @Unique
    private int matamoros$waterCalmTicks = 0;

    protected EnderManMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean isAngryAt(LivingEntity target) {
        if (this.matamoros$waterCalmTicks > 0 || !this.canAttack(target)) {
            return false;
        }
        return NeutralMob.super.isAngryAt(target) || this.matamoros$shouldAggroPlayer(target);
    }

    @Inject(method = "setTarget", at = @At("TAIL"))
    private void matamoros$setTarget$speedBonus(@Nullable LivingEntity target, CallbackInfo ci) {
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        if (target == null) {
            speed.removeModifier(ATTACK_SPEED_BONUS_ID);
        } 
        else if (!speed.hasModifier(ATTACK_SPEED_BONUS_ID)) {
            speed.addTransientModifier(ATTACK_SPEED_BONUS);
        }
    }

    @Inject(method = "customServerAiStep", at = @At("HEAD"))
    private void matamoros$customServerAiStep$waterCalm(CallbackInfo ci) {
        if (this.matamoros$waterCalmTicks > 0) {
            if (this.getTarget() != null) {
                this.setTarget(null);
            }
            this.matamoros$waterCalmTicks--;
        }
    }

    @Inject(method = "isLookingAtMe", at = @At("HEAD"), cancellable = true)
    private void matamoros$isLookingAtMe(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (this.matamoros$waterCalmTicks > 0 || (this.getTarget() == player && this.matamoros$shouldAggroPlayer(player))) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "hurt", at = @At("HEAD"))
    private void matamoros$hurt$waterCalm(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (this.level().isClientSide()) {
            return;
        }
        if (source.is(DamageTypes.DROWN)) {
            this.matamoros$calmFromWater();
            return;
        }
        if (source.getEntity() instanceof LivingEntity && !(source.getDirectEntity() instanceof ThrownPotion)) {
            this.matamoros$waterCalmTicks = 0;
        }
    }

    @Inject(method = "hurtWithCleanWater", at = @At("RETURN"))
    private void matamoros$hurtWithCleanWater$waterCalm(DamageSource source, ThrownPotion potion, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!this.level().isClientSide() && cir.getReturnValue()) {
            this.matamoros$calmFromWater();
        }
    }

    @Unique
    private void matamoros$calmFromWater() {
        this.matamoros$waterCalmTicks = WATER_CALM_TICKS;
        this.stopBeingAngry();
    }

    @Unique
    private boolean matamoros$shouldAggroPlayer(LivingEntity target) {
        if (this.matamoros$waterCalmTicks > 0 || !(target instanceof Player player)) {
            return false;
        }
        if (this.level() instanceof ServerLevel serverLevel && WorldDeathData.get(serverLevel).getDeaths() >= ModConfig.get().player.death.endermanAggroThresholdDeaths) {
            return true;
        }
        return player.getInventory().hasAnyMatching(stack -> stack.is(Items.ENDER_PEARL));
    }
}
