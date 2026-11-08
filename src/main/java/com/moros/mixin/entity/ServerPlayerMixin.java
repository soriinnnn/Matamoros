package com.moros.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.config.ModConfig;
import com.moros.crafting.time.CraftingProgressAccess;
import com.moros.equipment.effect.ArmorResistanceHandler;
import com.moros.player.attribute.FoodDataOwnerAccess;
import com.moros.player.attribute.PlayerAttributeHandler;
import com.moros.player.survival.PlayerRegenAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "onEffectRemoved", at = @At("RETURN"))
    private void matamoros$onEffectRemoved(MobEffectInstance effect, CallbackInfo ci) {
        if (effect.is(MobEffects.DAMAGE_RESISTANCE)) {
            ArmorResistanceHandler.updateResistance((ServerPlayer) (Object) this);
        }
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;broadcastChanges()V"))
    private void matamoros$tickCrafting(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.containerMenu instanceof CraftingProgressAccess access && access.matamoros$isCrafting()) {
            access.matamoros$tickCrafting();
        }
    }

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void matamoros$restoreFrom(ServerPlayer oldPlayer, boolean keepEverything, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.getFoodData() instanceof FoodDataOwnerAccess access) {
            access.matamoros$setPlayer(player);
        }
        PlayerAttributeHandler.updateMaxHealth(player);
        if (keepEverything && oldPlayer instanceof PlayerRegenAccess oldAccess && this instanceof PlayerRegenAccess newAccess) {
            newAccess.matamoros$setNaturalRegenTimer(oldAccess.matamoros$getNaturalRegenTimer());
        }
    }

    @WrapOperation(method = "startSleepInBed", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setRespawnPosition(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/BlockPos;FZZ)V"))
    private void matamoros$wrapSetSpawnPoint(ServerPlayer player, ResourceKey<Level> dimension, BlockPos pos, float angle, boolean forced, boolean sendMessage, Operation<Void> original) {
        if (ModConfig.get().player.whiteBedsDoNotSetSpawn && player.level().getBlockState(pos).getBlock() instanceof BedBlock bed && bed.getColor() == DyeColor.WHITE) {
            return;
        }
        original.call(player, dimension, pos, angle, forced, sendMessage);
    }
}
