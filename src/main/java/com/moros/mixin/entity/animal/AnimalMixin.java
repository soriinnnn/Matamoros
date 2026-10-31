package com.moros.mixin.entity.animal;

import com.moros.config.ModConfig;
import com.moros.core.registry.item.ModItems;
import com.moros.core.tag.ModTags;
import com.moros.feature.animal.tame.Tameable;
import com.moros.feature.animal.tame.TamingHandler;
import com.moros.feature.milk.milking.Milkable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Animal.class)
public abstract class AnimalMixin implements Milkable, Tameable {
    @Unique
    private long matamoros$milkTimer = 0L;
    
    @Unique
    private long matamoros$lastRefusalSoundTime = 0L;
    
    @Unique
    private boolean matamoros$tamed = false;
    
    @Unique
    private long matamoros$manureTimer = ModConfig.get().animals.manure.minIntervalTicks;

    @Override
    public long matamoros$getMilkTimer() {
        return this.matamoros$milkTimer;
    }

    @Override
    public void matamoros$setMilkTimer(long timer) {
        this.matamoros$milkTimer = timer;
    }

    @Override
    public long matamoros$getLastRefusalSoundTime() {
        return this.matamoros$lastRefusalSoundTime;
    }

    @Override
    public void matamoros$setLastRefusalSoundTime(long time) {
        this.matamoros$lastRefusalSoundTime = time;
    }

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
        tag.putBoolean("matamoros:tamed", this.matamoros$tamed);
        tag.putLong("matamoros:milk_timer", this.matamoros$milkTimer);
        if (((Animal) (Object) this).getType().is(ModTags.EntityTypes.PRODUCES_MANURE)) {
            tag.putLong("matamoros:manure_timer", this.matamoros$manureTimer);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("matamoros:tamed")) {
            this.matamoros$tamed = tag.getBoolean("matamoros:tamed");
        }
        if (tag.contains("matamoros:milk_timer")) {
            this.matamoros$milkTimer = tag.getLong("matamoros:milk_timer");
        }
        if (tag.contains("matamoros:manure_timer")) {   
            this.matamoros$manureTimer = tag.getLong("matamoros:manure_timer");
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult result = TamingHandler.handleAnimalInteract((Animal) (Object) this, player, hand);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method = "canFallInLove", at = @At("HEAD"), cancellable = true)
    private void matamoros$canFallInLove(CallbackInfoReturnable<Boolean> cir) {
        if (!TamingHandler.isTamed((Animal) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "finalizeSpawnChildFromBreeding", at = @At("TAIL"))
    private void matamoros$finalizeSpawnChildFromBreeding(ServerLevel level, Animal mate, AgeableMob child, CallbackInfo ci) {
        if (!(child instanceof Tameable childAccess)) {
            return;
        }
        if (TamingHandler.isTamed((Animal) (Object) this)) {
            childAccess.matamoros$setTamed(true);
        }
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void matamoros$aiStep(CallbackInfo ci) {
        Animal animal = (Animal) (Object) this;
        if (animal.level().isClientSide() || !animal.isAlive() || animal.isBaby()) {
            return;
        }
        if (!animal.getType().is(ModTags.EntityTypes.PRODUCES_MANURE)) {
            return;
        }
        if (this.matamoros$manureTimer > 0) {
            this.matamoros$manureTimer--;
            return;
        }
        animal.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (animal.getRandom().nextFloat() - animal.getRandom().nextFloat()) * 0.2F + 1.0F);
        animal.spawnAtLocation(ModItems.MANURE);
        animal.gameEvent(GameEvent.ENTITY_PLACE);
        this.matamoros$resetManureTimer(animal);
    }

    @Inject(method = "getBaseExperienceReward", at = @At("HEAD"), cancellable = true)
    private void matamoros$getBaseExperienceReward(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }

    @Unique
    private void matamoros$resetManureTimer(Animal animal) {
        int min = ModConfig.get().animals.manure.minIntervalTicks;
        int max = ModConfig.get().animals.manure.maxIntervalTicks;
        int diff = Math.max(1, max - min + 1);
        this.matamoros$manureTimer = min + animal.getRandom().nextInt(diff);
    }
}
