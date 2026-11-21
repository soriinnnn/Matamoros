package com.moros.feature.entity.animal.tame;

import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.tame.filter.TamingFilter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TamingHandler {
    private TamingHandler() {}
    
    public static InteractionResult handleAnimalInteract(Animal mob, Player player, InteractionHand hand) {
        if (shouldPassToOffhand(mob, player, hand)) {
            return InteractionResult.PASS;
        }
        InteractionResult result = tryTame(mob, player, hand);
        if (result.consumesAction()) {
            return result;
        }
        return null;
    }

    public static InteractionResult handleMountableInteract(Animal mob, Player player, InteractionHand hand) {
        InteractionResult result = handleAnimalInteract(mob, player, hand);
        if (result != null) {
            return result;
        }
        if (!isTamed(mob)) {
            return InteractionResult.sidedSuccess(mob.level().isClientSide());
        }
        return null;
    }

    public static boolean shouldPassToOffhand(Animal mob, Player player, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND && !mob.isFood(player.getMainHandItem()) && mob.isFood(player.getOffhandItem());
    }

    public static boolean isTamed(Mob mob) {
        if (mob instanceof TamableAnimal tamable && tamable.isTame()) {
            return true;
        }
        return mob instanceof Tameable access && access.matamoros$isTamed();
    }

    public static InteractionResult tryTame(Animal mob, Player player, InteractionHand hand) {
        if (!(mob instanceof Tameable access) || access.matamoros$isTamed()) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);
        if (!mob.isFood(stack)) {
            return InteractionResult.PASS;
        }
        if (!TamingFilter.canTame(mob, player, stack)) {
            return InteractionResult.PASS;
        }
        if (mob.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (FearHandler.isAfraid(mob)) {
            return InteractionResult.CONSUME;
        }

        access.matamoros$setTamed(true);
        stack.consume(1, player);
        if (mob.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getY() + 0.5D, mob.getZ(), 7, 0.3D, 0.3D, 0.3D, 0.0D);
        }
        return InteractionResult.CONSUME;
    }
}
