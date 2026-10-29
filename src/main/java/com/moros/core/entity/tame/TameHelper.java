package com.moros.core.entity.tame;

import com.moros.core.entity.fear.FearHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TameHelper {
    public static boolean isTamed(Mob mob) {
        if (mob instanceof TamableAnimal tamable && tamable.isTame()) {
            return true;
        }
        return mob instanceof TameAccess access && access.matamoros$isTamed();
    }

    public static boolean shouldPassToOffhand(Animal mob, Player player, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND && !mob.isFood(player.getMainHandItem()) && mob.isFood(player.getOffhandItem());
    }

    public static InteractionResult tryTame(Animal mob, Player player, InteractionHand hand) {
        if (!(mob instanceof TameAccess access) || access.matamoros$isTamed()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!mob.isFood(stack)) {
            return InteractionResult.PASS;
        }
        if (!(mob.level() instanceof ServerLevel serverLevel)) {
            return InteractionResult.sidedSuccess(true);
        }
        if (FearHelper.isAfraid(mob)) {
            return InteractionResult.sidedSuccess(false);
        }
        access.matamoros$setTamed(true);
        stack.consume(1, player);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getY() + 0.5D, mob.getZ(), 7, 0.3D, 0.3D, 0.3D, 0.0D);
        return InteractionResult.sidedSuccess(false);
    }
}
