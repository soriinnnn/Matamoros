package com.moros.feature.equipment.item;

import com.moros.feature.equipment.trait.AdamantiumTraits;
import com.moros.feature.equipment.trait.SilverTraits;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ModHoeItem extends HoeItem {
    public ModHoeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override @NotNull
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> resultHolder = AdamantiumTraits.useHoe(level, player, hand, getTier());
        if (resultHolder != null) {
            return resultHolder;
        }
        return super.use(level, player, hand);
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource damageSource) {
        return super.getAttackDamageBonus(target, damage, damageSource) + SilverTraits.getAttackDamageBonus(this, getTier(), target, damage, damageSource);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        SilverTraits.postHurtEnemy(stack, getTier(), target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        SilverTraits.appendToolHoverText(stack, getTier(), tooltipComponents);
        AdamantiumTraits.appendHoeHoverText(stack, getTier(), tooltipComponents);
    }
}
