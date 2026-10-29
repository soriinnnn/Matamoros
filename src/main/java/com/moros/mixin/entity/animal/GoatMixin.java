package com.moros.mixin.entity.animal;

import com.google.common.collect.ImmutableList;
import com.moros.core.config.ModConfig;
import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.FearType;
import com.moros.core.entity.fear.sensor.AnimalThreatSensor;
import com.moros.core.entity.milk.MilkHelper;
import com.moros.core.entity.milk.MilkTimerAccess;
import com.moros.core.entity.tame.TameHelper;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Goat.class)
public abstract class GoatMixin extends Animal implements MilkTimerAccess, FearAccess {
    @Final @Mutable @Shadow
    protected static ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    @Final @Mutable @Shadow
    protected static ImmutableList<SensorType<? extends Sensor<? super Goat>>> SENSOR_TYPES;
    @Unique
    private long matamoros$milkTimer = 0L;

    protected GoatMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void matamoros$createAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue()
            .add(Attributes.MAX_HEALTH, ModConfig.get().animals.stats.goatHealth)
            .add(Attributes.ATTACK_DAMAGE, ModConfig.get().animals.stats.goatAttackDamage));
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void matamoros$clinit(CallbackInfo ci) {
        MEMORY_TYPES = ImmutableList.<MemoryModuleType<?>>builder().addAll(MEMORY_TYPES).add(MemoryModuleType.AVOID_TARGET).build();
        SENSOR_TYPES = ImmutableList.<SensorType<? extends Sensor<? super Goat>>>builder().addAll(SENSOR_TYPES).add(new SensorType<>(AnimalThreatSensor::new)).build();
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Goat mob = (Goat) (Object) this;
        InteractionResult tameResult = TameHelper.tryTame(mob, player, hand);
        if (tameResult.consumesAction()) {
            cir.setReturnValue(tameResult);
            return;
        }
        InteractionResult milkResult = MilkHelper.tryMilk(mob, player, hand, ModConfig.get().animals.milk.goatCooldownTicks);
        if (milkResult.consumesAction()) {
            cir.setReturnValue(milkResult);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putLong("MatamorosMilkReadyTime", this.matamoros$milkTimer);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        this.matamoros$milkTimer = tag.getLong("MatamorosMilkReadyTime");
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
    public Set<FearType> matamoros$getFears() {
        return PREY_FEARS;
    }

    @Override
    public float matamoros$getDetectionDistance() {
        return ModConfig.get().fear.goat.detectionDistance;
    }

    @Override
    public float matamoros$getSneakDetectionDistance() {
        return ModConfig.get().fear.goat.sneakDetectionDistance;
    }

    @Override
    public float matamoros$getFleeSpeedModifier() {
        return ModConfig.get().fear.goat.fleeSpeedModifier;
    }
}
