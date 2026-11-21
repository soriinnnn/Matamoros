package com.moros.mixin.entity.animal;

import com.moros.feature.entity.animal.ai.GoalHandler;
import com.moros.feature.entity.animal.ai.goal.AnimalBreedGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalFearPlayerGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalFollowParentGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalLookAtGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalPanicGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomLookAroundGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomStrollGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalSwimGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalTemptGoal;
import com.moros.feature.entity.animal.ai.goal.sensor.AnimalPanicSensorGoal;
import com.moros.feature.entity.animal.fear.ThreatSensorGoal;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.production.AnimalProductionHandler;
import com.moros.config.AnimalsConfig;
import com.moros.config.ModConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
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
        AnimalsConfig.Chicken config = ModConfig.get().animals.chicken;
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
        AnimalsConfig.Chicken config = ModConfig.get().animals.chicken;
        this.matamoros$featherTimer = AnimalProductionHandler.tick(this, this.matamoros$featherTimer, Items.FEATHER, config.minFeatherIntervalTicks, config.maxFeatherIntervalTicks);
    }

    @Inject(method = "registerGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$registerGoals(CallbackInfo ci) {
        Chicken mob = (Chicken) (Object) this;

        ThreatSensorGoal sensor = new ThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new AnimalPanicSensorGoal(mob), 0);

        GoalHandler.addGoal(mob, new AnimalSwimGoal(mob), 1);
        GoalHandler.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 2);
        GoalHandler.addGoal(mob, new AnimalPanicGoal(mob, FearHandler.getFleeSpeed(mob)), 3);
        GoalHandler.addGoal(mob, new AnimalBreedGoal(mob, 1.0D), 4);
        GoalHandler.addGoal(mob, new AnimalTemptGoal(mob, 1.0D, stack -> stack.is(ItemTags.CHICKEN_FOOD)), 5);
        GoalHandler.addGoal(mob, new AnimalFollowParentGoal(mob, 1.1D), 6);
        GoalHandler.addGoal(mob, new AnimalRandomStrollGoal(mob, 1.0D), 7);
        GoalHandler.addGoal(mob, new AnimalLookAtGoal(mob, Player.class, 6.0F), 8);
        GoalHandler.addGoal(mob, new AnimalRandomLookAroundGoal(mob), 9);

        ci.cancel();
    }
}
