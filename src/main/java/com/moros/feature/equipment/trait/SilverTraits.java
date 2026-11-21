package com.moros.feature.equipment.trait;

import com.moros.config.ModConfig;
import com.moros.config.TraitsConfig;
import com.moros.feature.equipment.material.ModMaterialTiers;
import com.moros.foundation.util.ModColors;
import com.moros.foundation.util.ModFormatting;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class SilverTraits {
    private SilverTraits() {}
    
    public static float getAttackDamageBonus(Item item, Tier tier, Entity target, float damage, DamageSource damageSource) {
        if (tier != ModMaterialTiers.SILVER || !target.getType().is(EntityTypeTags.UNDEAD)) {
            return 0.0F;
        }
        boolean isFast = damageSource.getEntity() instanceof LivingEntity attacker ? isFastTool(attacker.getMainHandItem()) : isFastTool(item);
        float multiplier = isFast ? ModConfig.get().traits.silver.fastToolDamageMultiplier : ModConfig.get().traits.silver.slowToolDamageMultiplier;
        return damage * (multiplier - 1.0F);
    }

    public static void postHurtEnemy(ItemStack stack, Tier tier, LivingEntity target, LivingEntity attacker) {
        if (tier != ModMaterialTiers.SILVER || !target.isDeadOrDying() || !target.getType().is(EntityTypeTags.UNDEAD)) {
            return;
        }
        int ticks = isFastTool(stack) ? ModConfig.get().traits.silver.fastToolRegenTicks : ModConfig.get().traits.silver.slowToolRegenTicks;
        attacker.addEffect(new MobEffectInstance(MobEffects.REGENERATION, ticks, 1));
    }

    public static void appendToolHoverText(ItemStack stack, Tier tier, List<Component> tooltipComponents) {
        if (tier != ModMaterialTiers.SILVER) {
            return;
        }
        TraitsConfig.Silver config = ModConfig.get().traits.silver;
        boolean isFast = isFastTool(stack);
        float multiplier = isFast ? config.fastToolDamageMultiplier : config.slowToolDamageMultiplier;
        int ticks = isFast ? config.fastToolRegenTicks : config.slowToolRegenTicks;
        double seconds = ticks / 20.0D;
        String multiplierFormatted = ModFormatting.formatNumber(multiplier);
        String secondsFormatted = ModFormatting.formatNumber(seconds);
        tooltipComponents.add(Component.translatable("item.matamoros.silver.purification", multiplierFormatted).withColor(ModColors.SKY));
        tooltipComponents.add(Component.translatable("item.matamoros.silver.blessing", secondsFormatted).withColor(ModColors.SKY));
    }

    private static boolean isFastTool(ItemStack stack) {
        return getAttackSpeed(stack) > ModConfig.get().traits.silver.attackSpeedThreshold;
    }

    private static boolean isFastTool(Item item) {
        return getAttackSpeed(item) > ModConfig.get().traits.silver.attackSpeedThreshold;
    }

    private static double getAttackSpeed(ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (modifiers == null) {
            modifiers = stack.getItem().components().get(DataComponents.ATTRIBUTE_MODIFIERS);
        }
        return getAttackSpeed(modifiers);
    }

    private static double getAttackSpeed(Item item) {
        ItemAttributeModifiers modifiers = item.components().get(DataComponents.ATTRIBUTE_MODIFIERS);
        return getAttackSpeed(modifiers);
    }

    private static double getAttackSpeed(ItemAttributeModifiers modifiers) {
        if (modifiers == null) {
            return 4.0D;
        }
        double speed = 4.0D;
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.attribute().equals(Attributes.ATTACK_SPEED) && entry.slot().test(EquipmentSlot.MAINHAND)) {
                speed += entry.modifier().amount();
            }
        }
        return speed;
    }
}
