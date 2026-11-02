package com.moros.equipment.item;

import com.moros.config.ModConfig;
import com.moros.equipment.trait.SilverTraits;
import com.moros.core.util.ModColors;
import com.moros.core.util.ModFormatting;
import java.util.List;
import java.util.Set;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;

public class HammerItem extends TieredItem {
    public HammerItem(Tier tier, Properties properties) {
        super(tier, properties.component(DataComponents.TOOL, createToolProperties(tier)));
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource damageSource) {
        float bonus = super.getAttackDamageBonus(target, damage, damageSource);
        float multiplier = ModConfig.get().tools.combat.hammerSkeletonMultiplier;
        if (target.getType().is(EntityTypeTags.SKELETONS)) {
            bonus += damage * (multiplier - 1.0F);
        }
        bonus += SilverTraits.getAttackDamageBonus(this, getTier(), target, damage, damageSource);
        return bonus;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
        super.postHurtEnemy(stack, target, attacker);
        SilverTraits.postHurtEnemy(stack, getTier(), target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        float multiplier = ModConfig.get().tools.combat.hammerSkeletonMultiplier;
        tooltipComponents.add(Component.translatable("item.matamoros.hammer.tooltip", ModFormatting.formatNumber(multiplier)).withColor(ModColors.RUST));
        SilverTraits.appendToolHoverText(stack, getTier(), tooltipComponents);
    }

    private static Tool createToolProperties(Tier tier) {
        float speedMultiplier = ModConfig.get().tools.mining.hammerMiningSpeedMultiplier;
        List<Tool.Rule> rules = List.of(Tool.Rule.deniesDrops(tier.getIncorrectBlocksForDrops()), Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, tier.getSpeed() * speedMultiplier));
        return new Tool(rules, 1.0F, 1);
    }
}
