package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.GoalHelper;
import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.FearType;
import com.moros.core.entity.fear.behaviour.AnimalFearPlayerGoal;
import com.moros.core.entity.fear.sensor.AnimalThreatSensorGoal;
import com.moros.core.entity.tame.TameHelper;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Chicken.class)
public abstract class ChickenMixin extends Animal implements FearAccess {
    @Unique
    private int matamoros$featherTimer = 0;

    protected ChickenMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public Set<FearType> matamoros$getFears() {
        return PREY_FEARS;
    }

    @Override
    public float matamoros$getDetectionDistance() {
        return ModConfig.get().fear.chicken.detectionDistance;
    }

    @Override
    public float matamoros$getSneakDetectionDistance() {
        return ModConfig.get().fear.chicken.sneakDetectionDistance;
    }

    @Override
    public float matamoros$getFleeSpeedModifier() {
        return ModConfig.get().fear.chicken.fleeSpeedModifier;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putInt("MatamorosFeatherTime", this.matamoros$featherTimer);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        this.matamoros$featherTimer = tag.getInt("MatamorosFeatherTime");
    }

    @Override @NotNull
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = TameHelper.tryTame(this, player, hand);
        if (result.consumesAction()) {
            return result;
        }
        return super.mobInteract(player, hand);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Chicken mob = (Chicken) (Object) this;
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 1);
        GoalHelper.changeGoalPriority(mob, PanicGoal.class, 1);
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void matamoros$aiStep(CallbackInfo ci) {
        if (this.level().isClientSide() || !this.isAlive() || this.isBaby()) {
            return;
        }
        if (this.matamoros$featherTimer <= 0) {
            this.matamoros$resetFeatherTimer();
            return;
        }
        this.matamoros$featherTimer--;
        if (this.matamoros$featherTimer <= 0) {
            this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.spawnAtLocation(Items.FEATHER);
            this.gameEvent(GameEvent.ENTITY_PLACE);
            this.matamoros$resetFeatherTimer();
        }
    }

    @Unique
    private void matamoros$resetFeatherTimer() {
        int min = ModConfig.get().animals.chicken.minFeatherIntervalTicks;
        int max = ModConfig.get().animals.chicken.maxFeatherIntervalTicks;
        int diff = Math.max(1, max - min + 1);
        this.matamoros$featherTimer = min + this.random.nextInt(diff);
    }
}
