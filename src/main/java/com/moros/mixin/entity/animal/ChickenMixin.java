package com.moros.mixin.entity.animal;

import com.moros.animal.ai.GoalHandler;
import com.moros.animal.ai.behaviour.AnimalFearPlayerGoal;
import com.moros.animal.ai.sensor.AnimalThreatSensorGoal;
import com.moros.animal.production.AnimalProductionHandler;
import com.moros.config.AnimalsConfig;
import com.moros.config.ModConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Chicken.class)
public abstract class ChickenMixin extends Animal {
    @Unique
    private int matamoros$featherTimer = 0;

    protected ChickenMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void matamoros$init(EntityType<? extends Animal> entityType, Level level, CallbackInfo ci) {
        AnimalsConfig.ChickenConfig config = ModConfig.get().animals.chicken;
        this.matamoros$featherTimer = AnimalProductionHandler.getNextInterval(this.random, config.minFeatherIntervalTicks, config.maxFeatherIntervalTicks);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putInt("MatamorosFeatherTime", this.matamoros$featherTimer);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        this.matamoros$featherTimer = tag.getInt("MatamorosFeatherTime");
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void matamoros$aiStep(CallbackInfo ci) {
        AnimalsConfig.ChickenConfig config = ModConfig.get().animals.chicken;
        this.matamoros$featherTimer = AnimalProductionHandler.tick(this, this.matamoros$featherTimer, Items.FEATHER, config.minFeatherIntervalTicks, config.maxFeatherIntervalTicks);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Chicken mob = (Chicken) (Object) this;
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 1);
        GoalHandler.changeGoalPriority(mob, PanicGoal.class, 1);
    }
}
