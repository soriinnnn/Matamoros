package com.moros.mixin.entity.animal;

import com.moros.feature.entity.animal.aging.AnimalCatchUpHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AgeableMob.class)
public abstract class AgeableMobMixin extends PathfinderMob {
    @Unique
    private long matamoros$lastTickTime = -1L;

    protected AgeableMobMixin(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void matamoros$aiStep(CallbackInfo ci) {
        if (this.level().isClientSide()) {
            return;
        }
        AnimalCatchUpHandler.onTick((AgeableMob) (Object) this, this.matamoros$lastTickTime);
        this.matamoros$lastTickTime = this.level().getGameTime();
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putLong("matamoros:last_tick", this.matamoros$lastTickTime);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("matamoros:last_tick")) {
            this.matamoros$lastTickTime = tag.getLong("matamoros:last_tick");
        }
    }
}
