package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.GoalHelper;
import com.moros.core.entity.eat.EatBlockGoal;
import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.FearType;
import com.moros.core.entity.fear.behaviour.AnimalFearPlayerGoal;
import com.moros.core.entity.fear.sensor.AnimalThreatSensorGoal;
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
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Cow.class)
public abstract class CowMixin extends Animal implements MilkTimerAccess, FearAccess {
    @Unique
    private long matamoros$milkTimer = 0L;

    protected CowMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void matamoros$createAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue().add(Attributes.MAX_HEALTH, ModConfig.get().animals.stats.cowHealth));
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
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("MatamorosMilkReadyTime", this.matamoros$milkTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.matamoros$milkTimer = tag.getLong("MatamorosMilkReadyTime");
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Cow mob = (Cow) (Object) this;
        InteractionResult tameResult = TameHelper.tryTame(mob, player, hand);
        if (tameResult.consumesAction()) {
            cir.setReturnValue(tameResult);
            return;
        }
        InteractionResult milkResult = MilkHelper.tryMilk(mob, player, hand, ModConfig.get().animals.milk.cowCooldownTicks);
        if (milkResult.consumesAction()) {
            cir.setReturnValue(milkResult);
        }
    }

    @Override
    public Set<FearType> matamoros$getFears() {
        return PREY_FEARS;
    }

    @Override
    public float matamoros$getDetectionDistance() {
        return ModConfig.get().fear.cow.detectionDistance;
    }

    @Override
    public float matamoros$getSneakDetectionDistance() {
        return ModConfig.get().fear.cow.sneakDetectionDistance;
    }

    @Override
    public float matamoros$getFleeSpeedModifier() {
        return ModConfig.get().fear.cow.fleeSpeedModifier;
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Cow mob = (Cow) (Object) this;
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 1);
        GoalHelper.changeGoalPriority(mob, PanicGoal.class, 1);
        GoalHelper.addGoal(mob, new EatBlockGoal(mob), 4);
    }
}
