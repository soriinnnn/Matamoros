package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.GoalHelper;
import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.FearType;
import com.moros.core.entity.fear.behaviour.RabbitFearPlayerGoal;
import com.moros.core.entity.fear.sensor.RabbitThreatSensorGoal;
import com.moros.core.entity.tame.TameHelper;
import com.moros.mixin.entity.ai.AvoidEntityGoalAccessor;
import java.util.Set;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Rabbit.class)
public abstract class RabbitMixin extends Animal implements FearAccess {
    @Shadow
    public abstract Rabbit.Variant getVariant();

    protected RabbitMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void matamoros$createAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue().add(Attributes.MAX_HEALTH, ModConfig.get().animals.stats.rabbitHealth));
    }

    @Override @NotNull
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.getVariant() == Rabbit.Variant.EVIL) {
            return super.mobInteract(player, hand);
        }
        InteractionResult result = TameHelper.tryTame(this, player, hand);
        if (result.consumesAction()) {
            return result;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public Set<FearType> matamoros$getFears() {
        return PREY_FEARS;
    }

    @Override
    public float matamoros$getFleeSpeedModifier() {
        return ModConfig.get().fear.rabbit.fleeSpeedModifier;
    }

    @Override
    public float matamoros$getDetectionDistance() {
        return ModConfig.get().fear.rabbit.detectionDistance;
    }

    @Override
    public float matamoros$getSneakDetectionDistance() {
        return ModConfig.get().fear.rabbit.sneakDetectionDistance;
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Rabbit mob = (Rabbit) (Object) this;
        RabbitThreatSensorGoal sensor = new RabbitThreatSensorGoal(mob);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.changeGoalPriority(mob, FloatGoal.class, 0);
        GoalHelper.addGoal(mob, new RabbitFearPlayerGoal(mob, sensor), 1);
        GoalHelper.changeGoalPriority(mob, ClimbOnTopOfPowderSnowGoal.class, 1);
        GoalHelper.changeGoalPriority(mob, PanicGoal.class, 1);
        GoalHelper.removeGoal(mob, goal -> goal instanceof AvoidEntityGoal<?> avoid && ((AvoidEntityGoalAccessor) avoid).matamoros$getAvoidClass() == Player.class);
    }
}