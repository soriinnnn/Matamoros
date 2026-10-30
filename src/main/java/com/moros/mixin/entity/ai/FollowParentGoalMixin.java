package com.moros.mixin.entity.ai;

import com.moros.feature.animal.fear.FearHandler;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FollowParentGoal.class)
public abstract class FollowParentGoalMixin {
    @Shadow
    private Animal parent;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void matamoros$init(Animal animal, double speedModifier, CallbackInfo ci) {
        ((FollowParentGoal) (Object) this).setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;moveTo(Lnet/minecraft/world/entity/Entity;D)Z"), index = 1)
    private double matamoros$tick(double speed) {
        if (FearHandler.isAfraid(this.parent)) {
            return FearHandler.getFleeSpeed(this.parent);
        }
        return speed;
    }
}
