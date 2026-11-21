package com.moros.mixin.entity.animal;

import com.moros.feature.entity.animal.ai.GoalHandler;
import com.moros.feature.entity.animal.ai.goal.AnimalAttackPlayerGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalBreedGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalLeapAtTargetGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalLookAtGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalPanicGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomLookAroundGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomStrollGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalSwimGoal;
import com.moros.feature.entity.animal.ai.goal.sensor.AnimalPanicSensorGoal;
import com.moros.feature.entity.animal.ai.goal.sensor.WolfThreatSensorGoal;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.tame.TamingHandler;
import com.moros.config.ModConfig;
import java.util.Objects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Wolf.class)
public abstract class WolfMixin extends TamableAnimal {
    protected WolfMixin(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Wolf mob = (Wolf) (Object) this;

        GoalHandler.removeGoal(mob, goal ->
            goal instanceof FloatGoal ||
            goal instanceof PanicGoal ||
            goal instanceof BreedGoal ||
            goal instanceof WaterAvoidingRandomStrollGoal ||
            goal instanceof LookAtPlayerGoal ||
            goal instanceof RandomLookAroundGoal ||
            goal instanceof MeleeAttackGoal
        );

        WolfThreatSensorGoal sensor = new WolfThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new AnimalPanicSensorGoal(mob), 0);

        GoalHandler.addGoal(mob, new AnimalSwimGoal(mob), 1);
        GoalHandler.addGoal(mob, new AnimalLeapAtTargetGoal(mob, sensor, 0.4F), 2);
        GoalHandler.addGoal(mob, new AnimalAttackPlayerGoal(mob, sensor), 3);
        GoalHandler.addGoal(mob, new AnimalPanicGoal(mob, FearHandler.getFleeSpeed(mob)), 4);
        GoalHandler.changeGoalPriority(mob, SitWhenOrderedToGoal.class, 5);
        GoalHandler.changeGoalPriority(mob, AvoidEntityGoal.class, 6);
        GoalHandler.changeGoalPriority(mob, LeapAtTargetGoal.class, 7);
        GoalHandler.addGoal(mob, new MeleeAttackGoal(mob, ModConfig.get().fear.wolf.speedModifier, true), 8);
        GoalHandler.changeGoalPriority(mob, FollowOwnerGoal.class, 9);
        GoalHandler.addGoal(mob, new AnimalBreedGoal(mob, 1.0D), 10);
        GoalHandler.addGoal(mob, new AnimalRandomStrollGoal(mob, 1.0D), 11);
        GoalHandler.changeGoalPriority(mob, BegGoal.class, 12);
        GoalHandler.addGoal(mob, new AnimalLookAtGoal(mob, Player.class, 8.0F), 13);
        GoalHandler.addGoal(mob, new AnimalRandomLookAroundGoal(mob), 14);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Wolf mob = (Wolf) (Object) this;
        InteractionResult result = TamingHandler.handleAnimalInteract(mob, player, hand);
        if (result != null) {
            cir.setReturnValue(result);
            return;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (mob.isTame()) {
            if (this.tryEquipArmor(player, stack)) {
                cir.setReturnValue(InteractionResult.sidedSuccess(player.level().isClientSide()));
            }
            return;
        }
        if (!TamingHandler.isTamed(mob)) {
            return;
        }
        if (!mob.isFood(stack) || mob.isAngry()) {
            return;
        }
        if (!player.level().isClientSide()) {
            this.tryTame(player, stack);
        }
        cir.setReturnValue(InteractionResult.sidedSuccess(player.level().isClientSide()));
    }

    @Inject(method = "applyTamingSideEffects", at = @At("TAIL"))
    private void matamoros$applyTamingSideEffects(CallbackInfo ci) {
        if (!this.isTame()) {
            Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(ModConfig.get().animals.stats.wolfHealth);
        }
    }

    @Inject(method = "hasArmor", at = @At("HEAD"), cancellable = true)
    private void matamoros$hasArmor(CallbackInfoReturnable<Boolean> cir) {
        Wolf mob = (Wolf) (Object) this;
        if (this.isCanineArmor(mob.getBodyArmorItem())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "canArmorAbsorb", at = @At("HEAD"), cancellable = true)
    private void matamoros$canArmorAbsorb(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Unique
    private void tryTame(Player player, ItemStack stack) {
        stack.consume(1, player);
        if (this.random.nextInt(3) != 0) {
            this.level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED);
            return;
        }
        this.tame(player);
        this.navigation.stop();
        this.setTarget(null);
        this.setOrderedToSit(true);
        this.level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED);
    }

    @Unique
    private boolean tryEquipArmor(Player player, ItemStack stack) {
        Wolf mob = (Wolf) (Object) this;
        if (this.isCanineArmor(stack) && mob.isOwnedBy(player) && mob.getBodyArmorItem().isEmpty() && !mob.isBaby()) {
            mob.setBodyArmorItem(stack.copyWithCount(1));
            stack.consume(1, player);
            return true;
        }
        return false;
    }

    @Unique
    private boolean isCanineArmor(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof AnimalArmorItem animalArmor && animalArmor.getBodyType() == AnimalArmorItem.BodyType.CANINE;
    }
}
