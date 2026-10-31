package com.moros.mixin.entity.animal;

import com.moros.animal.ai.GoalHandler;
import com.moros.animal.ai.goal.AnimalBreedGoal;
import com.moros.animal.ai.goal.AnimalFollowParentGoal;
import com.moros.animal.ai.goal.AnimalLookAtGoal;
import com.moros.animal.ai.goal.AnimalPanicGoal;
import com.moros.animal.ai.goal.AnimalRandomLookAroundGoal;
import com.moros.animal.ai.goal.AnimalRandomStrollGoal;
import com.moros.animal.ai.goal.AnimalSwimGoal;
import com.moros.animal.ai.goal.AnimalTemptGoal;
import com.moros.animal.ai.goal.HorseFearPlayerGoal;
import com.moros.animal.ai.goal.sensor.AnimalPanicSensorGoal;
import com.moros.animal.ai.goal.sensor.AnimalThreatSensorGoal;
import com.moros.animal.fear.FearHandler;
import com.moros.animal.panic.PanicHandler;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.goal.RandomStandGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin {
    @Shadow
    protected abstract boolean canPerformRearing();

    @Inject(method = "registerGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$registerGoals(CallbackInfo ci) {
        AbstractHorse mob = (AbstractHorse) (Object) this;
        if (!(mob instanceof Horse) && !(mob instanceof Donkey) && !(mob instanceof Mule)) {
            return;
        }

        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new AnimalPanicSensorGoal(mob), 0);

        GoalHandler.addGoal(mob, new AnimalSwimGoal(mob), 1);
        GoalHandler.addGoal(mob, new HorseFearPlayerGoal(mob, sensor), 1);
        GoalHandler.addGoal(mob, new AnimalPanicGoal(mob, FearHandler.getFleeSpeed(mob)), 2);
        GoalHandler.addGoal(mob, new RunAroundLikeCrazyGoal(mob, 1.2D), 3);
        GoalHandler.addGoal(mob, new AnimalBreedGoal(mob, 1.0D), 4);
        GoalHandler.addGoal(mob, new AnimalTemptGoal(mob, 1.25D, stack -> stack.is(ItemTags.HORSE_TEMPT_ITEMS) || mob.isFood(stack)), 5);
        GoalHandler.addGoal(mob, new AnimalFollowParentGoal(mob, 1.0D), 6);
        GoalHandler.addGoal(mob, new AnimalRandomStrollGoal(mob, 0.7D), 7);
        GoalHandler.addGoal(mob, new AnimalLookAtGoal(mob, Player.class, 6.0F), 8);
        GoalHandler.addGoal(mob, new AnimalRandomLookAroundGoal(mob), 9);
        if (this.canPerformRearing()) {
            GoalHandler.addGoal(mob, new RandomStandGoal(mob), 10);
        }
        
        ci.cancel();
    }

    @Inject(method = "canEatGrass", at = @At("HEAD"), cancellable = true)
    private void matamoros$canEatGrass(CallbackInfoReturnable<Boolean> cir) {
        AbstractHorse mob = (AbstractHorse) (Object) this;
        if (FearHandler.isAfraid(mob) || PanicHandler.isPanicking(mob)) {
            cir.setReturnValue(false);
        }
    }
}
