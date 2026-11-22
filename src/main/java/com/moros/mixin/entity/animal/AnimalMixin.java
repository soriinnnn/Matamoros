package com.moros.mixin.entity.animal;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.feature.entity.animal.fear.FearType;
import com.moros.feature.entity.animal.fear.Fearful;
import com.moros.feature.entity.animal.health.AnimalHealthAccess;
import com.moros.feature.entity.animal.health.AnimalHealthHandler;
import com.moros.feature.entity.animal.health.AnimalHealthState;
import com.moros.feature.entity.animal.panic.Panickable;
import com.moros.feature.entity.animal.production.AnimalProductionHandler;
import com.moros.feature.entity.animal.tame.Tameable;
import com.moros.feature.entity.animal.tame.TamedAnimalBuffHandler;
import com.moros.feature.entity.animal.tame.TamingHandler;
import com.moros.config.AnimalsConfig;
import com.moros.config.ModConfig;
import com.moros.core.registry.ModItems;
import com.moros.core.tag.ModTags;
import com.moros.feature.farming.milk.milking.Milkable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Animal.class)
public abstract class AnimalMixin implements Tameable, Panickable, Fearful, Milkable, AnimalHealthAccess {
    @Unique
    private boolean matamoros$tamed = false;

    @Unique
    private boolean matamoros$panicking = false;

    @Unique
    private FearType matamoros$currentFear = FearType.NONE;

    @Unique
    private long matamoros$milkTimer = 0L;

    @Unique
    private long matamoros$lastRefusalSoundTime = 0L;

    @Unique
    private int matamoros$manureTimer = 0;

    @Unique
    private final AnimalHealthState matamoros$healthState = new AnimalHealthState();

    @Unique
    private boolean matamoros$clientIll = false;

    @Override
    public boolean matamoros$isTamed() {
        return this.matamoros$tamed;
    }

    @Override
    public void matamoros$setTamed(boolean tamed) {
        this.matamoros$tamed = tamed;
    }

    @Override
    public boolean matamoros$isPanicking() {
        return this.matamoros$panicking;
    }

    @Override
    public void matamoros$setPanicking(boolean panicking) {
        this.matamoros$panicking = panicking;
    }

    @Override
    public FearType matamoros$getCurrentFear() {
        return this.matamoros$currentFear;
    }

    @Override
    public void matamoros$setCurrentFear(FearType type) {
        if (type == null) {
            this.matamoros$currentFear = FearType.NONE;
            return;
        }
        this.matamoros$currentFear = type;
    }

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
    public AnimalHealthState matamoros$getHealthState() {
        return this.matamoros$healthState;
    }

    @Override
    public boolean matamoros$isIll() {
        return ((Animal) (Object) this).level().isClientSide() ? this.matamoros$clientIll : this.matamoros$healthState.isIll();
    }

    @Override
    public void matamoros$setIll(boolean ill) {
        this.matamoros$clientIll = ill;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void matamoros$init(EntityType<? extends Animal> entityType, Level level, CallbackInfo ci) {
        if (!entityType.is(ModTags.EntityTypes.PRODUCES_MANURE)) {
            return;
        }
        AnimalsConfig.Manure config = ModConfig.get().animals.manure;
        this.matamoros$manureTimer = AnimalProductionHandler.getNextInterval(((Animal) (Object) this).getRandom(), config.minIntervalTicks, config.maxIntervalTicks);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putBoolean("matamoros:tamed", this.matamoros$tamed);
        tag.putLong("matamoros:milk_timer", this.matamoros$milkTimer);
        this.matamoros$healthState.save(tag);
        if (((Animal) (Object) this).getType().is(ModTags.EntityTypes.PRODUCES_MANURE)) {
            tag.putInt("matamoros:manure_time", this.matamoros$manureTimer);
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
        this.matamoros$healthState.load(tag);
        if (tag.contains("matamoros:manure_time")) {
            this.matamoros$manureTimer = tag.getInt("matamoros:manure_time");
        }
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void matamoros$aiStep(CallbackInfo ci) {
        Animal animal = (Animal) (Object) this;
        AnimalHealthHandler.tick(animal, this.matamoros$healthState);
        TamedAnimalBuffHandler.tick(animal);
        if (!animal.getType().is(ModTags.EntityTypes.PRODUCES_MANURE)) {
            return;
        }
        AnimalsConfig.Manure config = ModConfig.get().animals.manure;
        this.matamoros$manureTimer = AnimalProductionHandler.tick(animal, this.matamoros$manureTimer, ModItems.MANURE, config.minIntervalTicks, config.maxIntervalTicks);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Animal animal = (Animal) (Object) this;
        InteractionResult diagResult = AnimalHealthHandler.handleDiagnostics(animal, player, hand);
        if (diagResult != null) {
            cir.setReturnValue(diagResult);
            return;
        }
        InteractionResult result = TamingHandler.handleAnimalInteract(animal, player, hand);
        if (result != null) {
            cir.setReturnValue(result);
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

    @WrapOperation(method = "finalizeSpawnChildFromBreeding", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean matamoros$finalizeSpawnChildFromBreeding$disableBreedingExperience(GameRules instance, GameRules.Key<GameRules.BooleanValue> key, Operation<Boolean> original) {
        return false;
    }

    @Inject(method = "canFallInLove", at = @At("HEAD"), cancellable = true)
    private void matamoros$canFallInLove(CallbackInfoReturnable<Boolean> cir) {
        Animal animal = (Animal) (Object) this;
        if (!TamingHandler.isTamed(animal) || AnimalHealthHandler.isIll(animal)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getBaseExperienceReward", at = @At("HEAD"), cancellable = true)
    private void matamoros$getBaseExperienceReward(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }
}
