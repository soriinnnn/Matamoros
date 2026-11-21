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
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Pig.class)
public abstract class PigMixin {
    @Inject(method = "registerGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$registerGoals(CallbackInfo ci) {
        Pig mob = (Pig) (Object) this;

        ThreatSensorGoal sensor = new ThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new AnimalPanicSensorGoal(mob), 0);

        GoalHandler.addGoal(mob, new AnimalSwimGoal(mob), 1);
        GoalHandler.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 2);
        GoalHandler.addGoal(mob, new AnimalPanicGoal(mob, FearHandler.getFleeSpeed(mob)), 3);
        GoalHandler.addGoal(mob, new AnimalBreedGoal(mob, 1.0D), 4);
        GoalHandler.addGoal(mob, new AnimalTemptGoal(mob, 1.2D, stack -> stack.is(ItemTags.PIG_FOOD) || stack.is(Items.CARROT_ON_A_STICK)), 5);
        GoalHandler.addGoal(mob, new AnimalFollowParentGoal(mob, 1.1D), 6);
        GoalHandler.addGoal(mob, new AnimalRandomStrollGoal(mob, 1.0D), 7);
        GoalHandler.addGoal(mob, new AnimalLookAtGoal(mob, Player.class, 6.0F), 8);
        GoalHandler.addGoal(mob, new AnimalRandomLookAroundGoal(mob), 9);

        ci.cancel();
    }
}
