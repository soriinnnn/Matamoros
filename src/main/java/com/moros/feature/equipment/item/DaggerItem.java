package com.moros.feature.equipment.item;

import com.moros.config.ModConfig;
import com.moros.feature.equipment.trait.SilverTraits;
import com.moros.foundation.util.ModColors;
import com.moros.foundation.util.ModFormatting;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class DaggerItem extends TieredItem {
    public DaggerItem(Tier tier, Properties properties) {
        super(tier, properties.component(DataComponents.TOOL, createToolProperties()));
    }

    private static Tool createToolProperties() {
        return new Tool(List.of(Tool.Rule.minesAndDrops(List.of(Blocks.COBWEB), 15.0F), Tool.Rule.overrideSpeed(BlockTags.SWORD_EFFICIENT, 1.5F)), 1.0F, 2);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource damageSource) {
        float bonus = super.getAttackDamageBonus(target, damage, damageSource);
        float multiplier = ModConfig.get().tools.combat.daggerAnimalMultiplier;
        if (target instanceof Animal) {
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
        float multiplier = ModConfig.get().tools.combat.daggerAnimalMultiplier;
        tooltipComponents.add(Component.translatable("item.matamoros.dagger.tooltip", ModFormatting.formatNumber(multiplier)).withColor(ModColors.CRIMSON));
        SilverTraits.appendToolHoverText(stack, getTier(), tooltipComponents);
    }
}
