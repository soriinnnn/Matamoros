package com.moros.core.entity.milk;

import com.moros.core.config.ModConfig;
import com.moros.core.registry.item.ModItems;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;

public final class MilkHelper {
    private static final Map<LivingEntity, Long> REFUSAL_SOUND_TIMERS = new WeakHashMap<>();
    private static final long REFUSAL_SOUND_COOLDOWN_TICKS = 20L;

    private static final Map<EntityType<?>, SoundEvent> REFUSAL_SOUNDS = Map.of(
            EntityType.COW, SoundEvents.COW_AMBIENT,
            EntityType.GOAT, SoundEvents.GOAT_AMBIENT,
            EntityType.MOOSHROOM, SoundEvents.COW_AMBIENT
    );

    private static final Map<EntityType<?>, SoundEvent> MILK_SOUNDS = Map.of(
            EntityType.COW, SoundEvents.COW_MILK,
            EntityType.GOAT, SoundEvents.GOAT_MILK,
            EntityType.MOOSHROOM, SoundEvents.COW_MILK
    );

    private MilkHelper() {}

    public static InteractionResult tryMilk(LivingEntity mob, Player player, InteractionHand hand, int maxCooldown) {
        if (!(mob instanceof MilkTimerAccess timerAccess)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (mob.isBaby() || (!stack.is(Items.BUCKET) && !stack.is(Items.BOWL))) {
            return InteractionResult.PASS;
        }
        if (stack.is(Items.BUCKET) && player.isCreative()) {
            return InteractionResult.PASS;
        }
        if (mob.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        long gameTime = mob.level().getGameTime();
        long milkTimer = timerAccess.matamoros$getMilkTimer();

        if (stack.is(Items.BUCKET)) {
            if (hasMilk(milkTimer, gameTime, maxCooldown, maxCooldown)) {
                timerAccess.matamoros$setMilkTimer(calculateNextTimer(milkTimer, gameTime, maxCooldown));
                return InteractionResult.PASS;
            }
            playRefusalSound(mob);
            return InteractionResult.sidedSuccess(false);
        }

        int bowlCooldown = ModConfig.get().animals.milk.bowlCooldownTicks;
        if (!hasMilk(milkTimer, gameTime, bowlCooldown, maxCooldown) && !player.isCreative()) {
            playRefusalSound(mob);
            return InteractionResult.sidedSuccess(false);
        }
        playMilkingSound(mob);
        fillContainer(player, hand, stack, ModItems.MILK_BOWL);
        if (!player.isCreative()) {
            timerAccess.matamoros$setMilkTimer(calculateNextTimer(milkTimer, gameTime, bowlCooldown));
        }
        return InteractionResult.sidedSuccess(false);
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
        long lastTime = REFUSAL_SOUND_TIMERS.getOrDefault(entity, 0L);
        if (gameTime - lastTime < REFUSAL_SOUND_COOLDOWN_TICKS) {
            return;
        }
        REFUSAL_SOUND_TIMERS.put(entity, gameTime);
        SoundEvent sound = REFUSAL_SOUNDS.get(entity.getType());
        if (sound != null) {
            entity.playSound(sound, 1.0F, 0.7F);
        }
    }

    public static void cleanseEffects(LivingEntity entity) {
        entity.removeAllEffects();
    }

    public static boolean removeLastEffect(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (entity instanceof EffectOrderAccess access) {
            Holder<MobEffect> lastEffect = access.matamoros$getLastEffect();
            if (lastEffect != null) {
                return entity.removeEffect(lastEffect);
            }
        }
        return false;
    }
}
