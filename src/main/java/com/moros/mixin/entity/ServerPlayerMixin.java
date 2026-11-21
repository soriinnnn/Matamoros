package com.moros.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.datafixers.util.Either;
import com.moros.config.ModConfig;
import com.moros.feature.player.survival.EffectRemovalAccess;
import com.moros.feature.world.dimension.ModDimensions;
import com.moros.feature.workstation.crafting.time.CraftingProgressAccess;
import com.moros.feature.equipment.effect.ArmorResistanceHandler;
import com.moros.feature.player.death.PlayerDeathAccess;
import com.moros.feature.player.death.PlayerDeathHandler;
import com.moros.feature.player.nutrition.PlayerNutritionAccess;
import com.moros.feature.player.nutrition.PlayerNutritionHandler;
import com.moros.feature.player.survival.*;
import com.moros.feature.world.moon.MoonPhaseType;
import com.moros.feature.world.moon.MoonSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Unique
    private long matamoros$sleepStartDayTime = -1;

    @Inject(method = "onEffectRemoved", at = @At("RETURN"))
    private void matamoros$onEffectRemoved(MobEffectInstance effect, CallbackInfo ci) {
        if ((Object) this instanceof EffectRemovalAccess access && access.matamoros$isRemovingAllEffects()) {
            return;
        }
        if (effect.is(MobEffects.DAMAGE_RESISTANCE)) {
            ArmorResistanceHandler.updateResistance((ServerPlayer) (Object) this);
        }
        if (effect.is(MobEffects.DIG_SLOWDOWN)) {
            PlayerEnvironmentHandler.updateRainExposure((ServerPlayer) (Object) this);
        }
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;broadcastChanges()V"))
    private void matamoros$tickCrafting(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.containerMenu instanceof CraftingProgressAccess access && access.matamoros$isCrafting()) {
            access.matamoros$tickCrafting();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void matamoros$tick(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        PlayerEnvironmentHandler.tick(player);
        PlayerSaturationHandler.tick(player);
        PlayerNutritionHandler.tick(player);
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void matamoros$die(DamageSource damageSource, CallbackInfo ci) {
        PlayerDeathHandler.onPlayerDeath((ServerPlayer) (Object) this);
    }

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void matamoros$restoreFrom(ServerPlayer oldPlayer, boolean keepEverything, CallbackInfo ci) {
        matamoros$restoreCustomAttributes(oldPlayer, keepEverything);
        PlayerDeathHandler.handleDeath((ServerPlayer) (Object) this, oldPlayer, keepEverything);
    }

    @Inject(method = "startSleepInBed", at = @At("HEAD"), cancellable = true)
    private void matamoros$startSleepInBed$moonPhaseRefusal(BlockPos pos, CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        MoonPhaseType phase = MoonSavedData.get(level).getCurrentPhase();
        if (phase == MoonPhaseType.BLOOD_MOON) {
            player.displayClientMessage(Component.translatable("message.matamoros.sleep.blood_moon"), true);
            cir.setReturnValue(Either.left(Player.BedSleepingProblem.OTHER_PROBLEM));
        }
        else if (phase == MoonPhaseType.FULL_MOON) {
            player.displayClientMessage(Component.translatable("message.matamoros.sleep.full_moon"), true);
            cir.setReturnValue(Either.left(Player.BedSleepingProblem.OTHER_PROBLEM));
        }
    }

    @Inject(method = "startSleepInBed", at = @At("RETURN"))
    private void matamoros$startSleepInBed(BlockPos pos, CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
        if (cir.getReturnValue() != null && cir.getReturnValue().right().isPresent()) {
            this.matamoros$sleepStartDayTime = ((ServerPlayer) (Object) this).serverLevel().getDayTime();
        }
    }

    @Inject(method = "stopSleepInBed", at = @At("HEAD"))
    private void matamoros$stopSleepInBed(boolean wakeImmediately, boolean updateSleepingPlayers, CallbackInfo ci) {
        if (this.matamoros$sleepStartDayTime >= 0) {
            long timeSlept = ((ServerPlayer) (Object) this).serverLevel().getDayTime() - this.matamoros$sleepStartDayTime;
            PlayerSleepHandler.handleWakeUp((ServerPlayer) (Object) this, timeSlept);
            this.matamoros$sleepStartDayTime = -1;
        }
    }

    @WrapOperation(method = "startSleepInBed", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setRespawnPosition(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/BlockPos;FZZ)V"))
    private void matamoros$wrapSetSpawnPoint(ServerPlayer player, ResourceKey<Level> dimension, BlockPos pos, float angle, boolean forced, boolean sendMessage, Operation<Void> original) {
        if (ModConfig.get().player.sleep.whiteBedsDoNotSetSpawn && player.level().getBlockState(pos).getBlock() instanceof BedBlock bed && bed.getColor() == DyeColor.WHITE) {
            return;
        }
        original.call(player, dimension, pos, angle, forced, sendMessage);
    }
    
    @WrapOperation(method = "startSleepInBed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isDay()Z"))
    private boolean matamoros$restrictSleepTime(Level level, Operation<Boolean> original) {
        if (original.call(level)) {
            return true;
        }
        long timeOfDay = level.getDayTime() % 24000L;
        return timeOfDay < ModConfig.get().player.sleep.minSleepTime || timeOfDay > ModConfig.get().player.sleep.maxSleepTime;
    }

    @Inject(method = "startSleepInBed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isDay()Z"), cancellable = true)
    private void matamoros$startSleepInBed$underworldRefusal(BlockPos pos, CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.level().dimension() == ModDimensions.UNDERWORLD_LEVEL) {
            player.displayClientMessage(Component.translatable("message.matamoros.sleep.underworld"), true);
            cir.setReturnValue(Either.left(Player.BedSleepingProblem.OTHER_PROBLEM));
        }
    }
    
    @Unique
    private void matamoros$restoreCustomAttributes(ServerPlayer oldPlayer, boolean keepEverything) {
        if (keepEverything) {
            if (oldPlayer instanceof PlayerRegenAccess oldAccess && this instanceof PlayerRegenAccess newAccess) {
                newAccess.matamoros$setNaturalRegenTimer(oldAccess.matamoros$getNaturalRegenTimer());
            }
            if (oldPlayer instanceof PlayerNutritionAccess oldAccess && this instanceof PlayerNutritionAccess newAccess) {
                newAccess.matamoros$setPhytonutrients(oldAccess.matamoros$getPhytonutrients());
                newAccess.matamoros$setSugar(oldAccess.matamoros$getSugar());
            }
        }
        if (oldPlayer instanceof PlayerDeathAccess oldAccess && this instanceof PlayerDeathAccess newAccess) {
            newAccess.matamoros$setDiedBefore(oldAccess.matamoros$hasDiedBefore());
        }
        if (oldPlayer instanceof PlayerFirstJoinAccess oldAccess && this instanceof PlayerFirstJoinAccess newAccess) {
            newAccess.matamoros$setJoinedBefore(oldAccess.matamoros$hasJoinedBefore());
            newAccess.matamoros$setSaturationTargetPlayTime(oldAccess.matamoros$getSaturationTargetPlayTime());
        }
    }
}
