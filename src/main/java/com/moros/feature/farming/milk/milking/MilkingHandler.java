package com.moros.feature.farming.milk.milking;

import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.health.AnimalHealthHandler;
import com.moros.feature.entity.animal.tame.TamingHandler;
import java.util.Map;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;

public final class MilkingHandler {
    private static final long REFUSAL_SOUND_COOLDOWN_TICKS = 20L;

    private static final Map<EntityType<?>, SoundEvent> REFUSAL_SOUNDS = Map.of(
        EntityType.COW, SoundEvents.COW_AMBIENT,
        EntityType.GOAT, SoundEvents.GOAT_AMBIENT,
        EntityType.MOOSHROOM, SoundEvents.COW_AMBIENT,
        EntityType.SHEEP, SoundEvents.SHEEP_AMBIENT
    );

    private static final Map<EntityType<?>, SoundEvent> MILK_SOUNDS = Map.of(
        EntityType.COW, SoundEvents.COW_MILK,
        EntityType.GOAT, SoundEvents.GOAT_MILK,
        EntityType.MOOSHROOM, SoundEvents.COW_MILK,
        EntityType.SHEEP, SoundEvents.COW_MILK
    );

    private MilkingHandler() {}

    public static InteractionResult tryMilk(LivingEntity mob, Player player, InteractionHand hand, int maxCooldown) {
        if (!(mob instanceof Milkable milkable)) {
            return InteractionResult.PASS;
        }

        ItemStack stack = player.getItemInHand(hand);
        Optional<MilkContainer> containerOpt = MilkContainer.fromStack(stack);
        if (mob.isBaby() || containerOpt.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (mob.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (mob instanceof Animal animal && !player.isCreative()) {
            if (!TamingHandler.isTamed(animal) || FearHandler.isAfraid(animal) || AnimalHealthHandler.isIll(animal)) {
                playRefusalSound(mob);
                return InteractionResult.CONSUME;
            }
        }

        MilkContainer container = containerOpt.get();
        int cooldownCost = container.calculateCooldown(maxCooldown);
        long gameTime = mob.level().getGameTime();
        long milkTimer = milkable.matamoros$getMilkTimer();
        
        if (!hasMilk(milkTimer, gameTime, cooldownCost, maxCooldown) && !player.isCreative()) {
            playRefusalSound(mob);
            return InteractionResult.CONSUME;
        }
        if (!player.isCreative()) {
            milkable.matamoros$setMilkTimer(calculateNextTimer(milkTimer, gameTime, cooldownCost));
        }
        
        playMilkingSound(mob);
        fillContainer(player, hand, stack, container.getFilledItem());
        return InteractionResult.CONSUME;
    }

    public static boolean tryConsumeCooldown(LivingEntity mob, Player player, int cooldownCost, int maxCooldown) {
        if (!(mob instanceof Milkable milkable)) {
            return false;
        }
        if (mob.level().isClientSide()) {
            return true;
        }
        if (mob instanceof Animal animal && !player.isCreative()) {
            if (!TamingHandler.isTamed(animal) || FearHandler.isAfraid(animal) || AnimalHealthHandler.isIll(animal)) {
                playRefusalSound(mob);
                return false;
            }
        }

        long gameTime = mob.level().getGameTime();
        long milkTimer = milkable.matamoros$getMilkTimer();

        if (!hasMilk(milkTimer, gameTime, cooldownCost, maxCooldown) && !player.isCreative()) {
            playRefusalSound(mob);
            return false;
        }
        if (!player.isCreative()) {
            milkable.matamoros$setMilkTimer(calculateNextTimer(milkTimer, gameTime, cooldownCost));
        }
        return true;
    }

    public static boolean hasMilk(long milkTimer, long gameTime, int cost, int maxCapacity) {
        long debt = Math.max(0L, milkTimer - gameTime);
        return debt + cost <= maxCapacity;
    }

    public static long calculateNextTimer(long milkTimer, long gameTime, int cost) {
        return Math.max(milkTimer, gameTime) + cost;
    }

    public static void fillContainer(Player player, InteractionHand hand, ItemStack emptyStack, Item filledItem) {
        ItemStack filledResult = ItemUtils.createFilledResult(emptyStack, player, new ItemStack(filledItem));
        player.setItemInHand(hand, filledResult);
    }

    public static void playMilkingSound(LivingEntity entity) {
        SoundEvent sound = MILK_SOUNDS.get(entity.getType());
        if (sound != null) {
            entity.playSound(sound, 1.0F, 1.0F);
        }
    }

    public static void playRefusalSound(LivingEntity entity) {
        long gameTime = entity.level().getGameTime();
        if (entity instanceof Milkable milkable) {
            long lastTime = milkable.matamoros$getLastRefusalSoundTime();
            if (gameTime - lastTime < REFUSAL_SOUND_COOLDOWN_TICKS) {
                return;
            }
            milkable.matamoros$setLastRefusalSoundTime(gameTime);
        }
        SoundEvent sound = REFUSAL_SOUNDS.get(entity.getType());
        if (sound != null) {
            entity.playSound(sound, 1.0F, 0.7F);
        }
    }
}
