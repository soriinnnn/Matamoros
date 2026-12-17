package com.moros.mixin.entity.animal;

import net.minecraft.world.entity.animal.Fox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Fox.class)
public abstract class FoxMixin {
    @Unique
    private static final double FLEE_WALK_SPEED = 1.8D;

    @Unique
    private static final double FLEE_SPRINT_SPEED = 2.0D;

    @ModifyArgs(method = "registerGoals", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/AvoidEntityGoal;<init>(Lnet/minecraft/world/entity/PathfinderMob;Ljava/lang/Class;FDDLjava/util/function/Predicate;)V"))
    private void matamoros$registerGoals$fleeSpeed(Args args) {
        args.set(3, FLEE_WALK_SPEED);
        args.set(4, FLEE_SPRINT_SPEED);
    }
}
