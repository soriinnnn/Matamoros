package com.moros.feature.equipment.effect;

import com.moros.foundation.tag.ModTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class CorrosionEffect extends MobEffect {
    private static final int COLOR = 0x2E4A28;
    private static final int TICK_INTERVAL = 20;
    private static final float BASE_CORROSION_RATIO = 0.01F;
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    public CorrosionEffect() {
        super(MobEffectCategory.HARMFUL, COLOR);
    }

    public static boolean isCorrodible(ItemStack stack) {
        return !stack.isEmpty() && stack.isDamageableItem() && !stack.is(ModTags.Items.CORROSION_IMMUNE);
    }

    public static boolean corrodeArmor(LivingEntity target, float damageRatio) {
        boolean damaged = false;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (corrodeStack(target.getItemBySlot(slot), target, slot, damageRatio)) {
                damaged = true;
            }
        }
        return damaged;
    }

    public static boolean corrodeStack(ItemStack stack, LivingEntity owner, EquipmentSlot slot, float damageRatio) {
        if (!isCorrodible(stack)) {
            return false;
        }
        int damage = Math.max(1, Math.round(stack.getMaxDamage() * damageRatio));
        stack.hurtAndBreak(damage, owner, slot);
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % TICK_INTERVAL == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) {
            return true;
        }
        float ratio = (amplifier + 1) * BASE_CORROSION_RATIO;
        if (corrodeArmor(entity, ratio)) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 0.4F, 2.0F);
        }
        return true;
    }
}
