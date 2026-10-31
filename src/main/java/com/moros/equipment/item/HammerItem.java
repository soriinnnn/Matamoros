package com.moros.equipment.item;

import com.moros.config.ModConfig;
import com.moros.equipment.trait.SilverTraits;
import com.moros.core.util.ModColors;
import com.moros.core.util.ModFormatting;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

public class HammerItem extends DiggerItem {
    public HammerItem(Tier tier, Properties properties) {
        super(tier, BlockTags.MINEABLE_WITH_PICKAXE, properties);
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource damageSource) {
        float bonus = super.getAttackDamageBonus(target, damage, damageSource);
        float multiplier = ModConfig.get().tools.hammer.skeletonDamageMultiplier;
        if (target.getType().is(EntityTypeTags.SKELETONS)) {
            bonus += damage * (multiplier - 1.0F);
        }
        bonus += SilverTraits.getAttackDamageBonus(this, getTier(), target, damage, damageSource);
        return bonus;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        SilverTraits.postHurtEnemy(stack, getTier(), target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        float multiplier = ModConfig.get().tools.hammer.skeletonDamageMultiplier;
        tooltipComponents.add(Component.translatable("item.matamoros.hammer.tooltip", ModFormatting.formatNumber(multiplier)).withColor(ModColors.RUST));
        SilverTraits.appendToolHoverText(stack, getTier(), tooltipComponents);
    }
}
