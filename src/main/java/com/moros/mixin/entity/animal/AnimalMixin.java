package com.moros.mixin.entity.animal;

import com.moros.core.entity.tame.TameAccess;
import com.moros.core.entity.tame.TameHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Animal.class)
public abstract class AnimalMixin implements TameAccess {
    @Unique
    private boolean matamoros$tamed = false;

    @Override
    public boolean matamoros$isTamed() {
        return this.matamoros$tamed;
    }

    @Override
    public void matamoros$setTamed(boolean tamed) {
        this.matamoros$tamed = tamed;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putBoolean("MatamorosTamed", this.matamoros$tamed);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        this.matamoros$tamed = tag.getBoolean("MatamorosTamed");
    }

    @Inject(method = "canFallInLove", at = @At("HEAD"), cancellable = true)
    private void matamoros$canFallInLove(CallbackInfoReturnable<Boolean> cir) {
        if (!TameHelper.isTamed((Animal) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "finalizeSpawnChildFromBreeding", at = @At("TAIL"))
    private void matamoros$finalizeSpawnChildFromBreeding(ServerLevel level, Animal mate, AgeableMob child, CallbackInfo ci) {
        if (!(child instanceof TameAccess childAccess)) {
            return;
        }
        if (TameHelper.isTamed((Animal) (Object) this)) {
            childAccess.matamoros$setTamed(true);
        }
    }

    @Inject(method = "getBaseExperienceReward", at = @At("HEAD"), cancellable = true)
    private void matamoros$getBaseExperienceReward(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }
}
