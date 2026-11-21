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
import com.moros.feature.entity.animal.diet.EatBlockGoal;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.config.ModConfig;
import com.moros.feature.farming.milk.milking.MilkingHandler;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Cow.class)
public abstract class CowMixin extends Animal {
    protected CowMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "registerGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$registerGoals(CallbackInfo ci) {
        Cow mob = (Cow) (Object) this;

        ThreatSensorGoal sensor = new ThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new AnimalPanicSensorGoal(mob), 0);

        GoalHandler.addGoal(mob, new AnimalSwimGoal(mob), 1);
        GoalHandler.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 2);
        GoalHandler.addGoal(mob, new AnimalPanicGoal(mob, FearHandler.getFleeSpeed(mob)), 3);
        GoalHandler.addGoal(mob, new AnimalBreedGoal(mob, 1.0D), 4);
        GoalHandler.addGoal(mob, new AnimalTemptGoal(mob, 1.25D, stack -> stack.is(ItemTags.COW_FOOD)), 5);
        GoalHandler.addGoal(mob, new AnimalFollowParentGoal(mob, 1.25D), 6);
        GoalHandler.addGoal(mob, new EatBlockGoal(mob), 7);
        GoalHandler.addGoal(mob, new AnimalRandomStrollGoal(mob, 1.0D), 8);
        GoalHandler.addGoal(mob, new AnimalLookAtGoal(mob, Player.class, 6.0F), 9);
        GoalHandler.addGoal(mob, new AnimalRandomLookAroundGoal(mob), 10);

        ci.cancel();
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Cow mob = (Cow) (Object) this;
        InteractionResult milkResult = MilkingHandler.tryMilk(mob, player, hand, ModConfig.get().animals.milk.cowCooldownTicks);
        if (milkResult.consumesAction()) {
            cir.setReturnValue(milkResult);
        }
    }
}
