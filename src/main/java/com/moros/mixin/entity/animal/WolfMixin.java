package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.ai.GoalHelper;
import com.moros.feature.animal.fear.behaviour.AnimalAttackPlayerGoal;
import com.moros.feature.animal.fear.behaviour.AnimalLeapAtTargetGoal;
import com.moros.feature.animal.fear.sensor.WolfThreatSensorGoal;
import com.moros.feature.animal.tame.TamingHandler;
import java.util.Objects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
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

    @Inject(method = "applyTamingSideEffects", at = @At("TAIL"))
    private void matamoros$applyTamingSideEffects(CallbackInfo ci) {
        if (!this.isTame()) {
            Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(ModConfig.get().animals.stats.wolfHealth);
        }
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

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Wolf mob = (Wolf) (Object) this;
        WolfThreatSensorGoal sensor = new WolfThreatSensorGoal(mob);
        GoalHelper.changeGoalPriority(mob, FloatGoal.class, 0);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.addGoal(mob, new AnimalLeapAtTargetGoal(mob, sensor, 0.4F), 1);
        GoalHelper.addGoal(mob, new AnimalAttackPlayerGoal(mob, sensor), 2);
        GoalHelper.changeGoalPriority(mob, TamableAnimal.TamableAnimalPanicGoal.class, 2);
        GoalHelper.changeGoalPriority(mob, SitWhenOrderedToGoal.class, 3);
        GoalHelper.changeGoalPriority(mob, AvoidEntityGoal.class, 4);
        GoalHelper.removeGoal(mob, goal -> goal.getClass() == MeleeAttackGoal.class);
        GoalHelper.addGoal(mob, new MeleeAttackGoal(mob, ModConfig.get().fear.wolf.speedModifier, true), 5);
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
}
