package com.moros.mixin.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.config.ModConfig;
import com.moros.feature.world.spawner.SpawnerExhaustionAccess;
import com.moros.feature.world.spawner.SpawnerExhaustionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BaseSpawner.class)
public abstract class BaseSpawnerMixin implements SpawnerExhaustionAccess {
    @Shadow private double spin;
    @Shadow private double oSpin;

    @Unique
    private int matamoros$totalSpawnedCount = 0;

    @Override
    public int matamoros$getTotalSpawnedCount() {
        return this.matamoros$totalSpawnedCount;
    }

    @Override
    public void matamoros$setTotalSpawnedCount(int count) {
        this.matamoros$totalSpawnedCount = Math.max(0, count);
    }
     
    @Inject(method = "clientTick", at = @At("HEAD"), cancellable = true)
    private void matamoros$clientTick$stopWhenExhausted(Level level, BlockPos blockPos, CallbackInfo ci) {
        if (!SpawnerExhaustionHandler.isExhausted(this.matamoros$totalSpawnedCount)) {
            return;
        }
        this.oSpin = this.spin;
        ci.cancel();
    }

    @Inject(method = "serverTick", at = @At("HEAD"), cancellable = true)
    private void matamoros$serverTick$stopWhenExhausted(ServerLevel serverLevel, BlockPos blockPos, CallbackInfo ci) {
        if (SpawnerExhaustionHandler.isExhausted(this.matamoros$totalSpawnedCount)) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "serverTick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/BaseSpawner;spawnCount:I", opcode = Opcodes.GETFIELD))
    private int matamoros$serverTick$limitLoopCount(BaseSpawner instance, Operation<Integer> original) {
        if (SpawnerExhaustionHandler.isExhausted(this.matamoros$totalSpawnedCount)) {
            return 0;
        }
        return original.call(instance);
    }

    @Inject(method = "serverTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;levelEvent(ILnet/minecraft/core/BlockPos;I)V"))
    private void matamoros$serverTick$recordSpawn(ServerLevel serverLevel, BlockPos blockPos, CallbackInfo ci) {
        if (ModConfig.get().world.spawners.limitSpawnerSpawns) {
            this.matamoros$totalSpawnedCount++;
            SpawnerExhaustionHandler.markDirtyAndSync((BaseSpawner) (Object) this, serverLevel, blockPos);
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void matamoros$load$readTotalSpawnedCount(@Nullable Level level, BlockPos blockPos, CompoundTag compoundTag, CallbackInfo ci) {
        if (compoundTag.contains(SpawnerExhaustionHandler.TOTAL_SPAWNED_COUNT_TAG, Tag.TAG_ANY_NUMERIC)) {
            this.matamoros$totalSpawnedCount = Math.max(0, compoundTag.getInt(SpawnerExhaustionHandler.TOTAL_SPAWNED_COUNT_TAG));
        }
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void matamoros$save$writeTotalSpawnedCount(CompoundTag compoundTag, CallbackInfoReturnable<CompoundTag> cir) {
        cir.getReturnValue().putInt(SpawnerExhaustionHandler.TOTAL_SPAWNED_COUNT_TAG, this.matamoros$totalSpawnedCount);
    }
}
