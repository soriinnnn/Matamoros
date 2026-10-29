package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.tame.TameAccess;
import com.moros.core.entity.tame.TameHelper;
import com.moros.core.registry.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.gameevent.GameEvent;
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
    @Unique
    private int matamoros$manureTimer = 0;

    @Override
    public boolean matamoros$isTamed() {
        return this.matamoros$tamed;
    }

    @Override
    public void matamoros$setTamed(boolean tamed) {
        this.matamoros$tamed = tamed;
    }

    @Unique
    private void matamoros$resetManureTimer(Animal animal) {
        int min = ModConfig.get().animals.manure.minIntervalTicks;
        int max = ModConfig.get().animals.manure.maxIntervalTicks;
        int diff = Math.max(1, max - min + 1);
        this.matamoros$manureTimer = min + animal.getRandom().nextInt(diff);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putBoolean("MatamorosTamed", this.matamoros$tamed);
        tag.putInt("MatamorosManureTime", this.matamoros$manureTimer);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        this.matamoros$tamed = tag.getBoolean("MatamorosTamed");
        this.matamoros$manureTimer = tag.getInt("MatamorosManureTime");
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

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void matamoros$aiStep(CallbackInfo ci) {
        Animal animal = (Animal) (Object) this;
        if (animal.level().isClientSide() || !animal.isAlive() || animal.isBaby()) {
            return;
        }
        if (this.matamoros$manureTimer <= 0) {
            this.matamoros$resetManureTimer(animal);
            return;
        }
        this.matamoros$manureTimer--;
        if (this.matamoros$manureTimer <= 0) {
            animal.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (animal.getRandom().nextFloat() - animal.getRandom().nextFloat()) * 0.2F + 1.0F);
            animal.spawnAtLocation(ModItems.MANURE);
            animal.gameEvent(GameEvent.ENTITY_PLACE);
            this.matamoros$resetManureTimer(animal);
        }
    }

    @Inject(method = "getBaseExperienceReward", at = @At("HEAD"), cancellable = true)
    private void matamoros$getBaseExperienceReward(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }
}
