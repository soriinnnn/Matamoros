package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.GoalHelper;
import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.behaviour.AnimalAttackPlayerGoal;
import com.moros.core.entity.fear.behaviour.AnimalLeapAtTargetGoal;
import com.moros.core.entity.fear.sensor.WolfThreatSensorGoal;
import com.moros.core.entity.tame.TameHelper;
import java.util.Objects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Wolf.class)
public abstract class WolfMixin extends TamableAnimal implements FearAccess {
    protected WolfMixin(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void matamoros$createAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue()
            .add(Attributes.MAX_HEALTH, ModConfig.get().animals.stats.wolfHealth)
            .add(Attributes.ATTACK_DAMAGE, ModConfig.get().animals.stats.wolfAttackDamage)
            .add(Attributes.KNOCKBACK_RESISTANCE, ModConfig.get().animals.stats.wolfKnockbackResistance));
    }

    @Inject(method = "applyTamingSideEffects", at = @At("TAIL"))
    private void matamoros$applyTamingSideEffects(CallbackInfo ci) {
        if (!this.isTame()) {
            Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(ModConfig.get().animals.stats.wolfHealth);
        }
    }

    @Override
    public float matamoros$getDetectionDistance() {
        return ModConfig.get().fear.wolf.detectionDistance;
    }

    @Override
    public float matamoros$getSneakDetectionDistance() {
        return ModConfig.get().fear.wolf.sneakDetectionDistance;
    }

    @Override
    public float matamoros$getFleeSpeedModifier() {
        return ModConfig.get().fear.wolf.speedModifier;
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Wolf mob = (Wolf) (Object) this;
        if (mob.isTame()) {
            return;
        }
        
        if (TameHelper.shouldPassToOffhand(mob, player, hand)) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }
        InteractionResult tameResult = TameHelper.tryTame(mob, player, hand);
        if (tameResult.consumesAction()) {
            cir.setReturnValue(tameResult);
            return;
        }
        if (!TameHelper.isTamed(mob)) {
            return;
        }
        
        ItemStack stack = player.getItemInHand(hand);
        if (!mob.isFood(stack) || mob.isAngry()) {
            return;
        }
        if (!player.level().isClientSide()) {
            this.tryTame(player, stack);
        }
        cir.setReturnValue(InteractionResult.sidedSuccess(player.level().isClientSide()));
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
}
