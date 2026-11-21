package com.moros.feature.entity.monster.util;

import com.moros.foundation.tag.CommonTags;
import com.moros.foundation.tag.ModTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ItemStack;

public final class MobDamageHelper {
    private MobDamageHelper() {}

    public static boolean isInvulnerableTo(LivingEntity entity, DamageSource source) {
        if (entity instanceof Slime slime) {
            return isSlimeInvulnerable(slime, source);
        }
        EntityType<?> type = entity.getType();
        if (type == EntityType.BLAZE || type == EntityType.WITHER_SKELETON) {
            return isImmuneToNonEnchantedAttack(source);
        }
        return false;
    }

    public static boolean isImmuneToNonEnchantedAttack(DamageSource source) {
        if (source.isCreativePlayer() || !source.is(ModTags.DamageTypes.BLOCKED_UNLESS_ENCHANTED)) {
            return false;
        }
        ItemStack weapon = source.getWeaponItem();
        return weapon == null || !weapon.isEnchanted();
    }
    
    private static boolean isSlimeInvulnerable(Slime slime, DamageSource source) {
        if (source.isCreativePlayer()) {
            return false;
        }
        if (source.is(DamageTypes.ARROW)) {
            return true;
        }
        if (slime.getType() == EntityType.MAGMA_CUBE) {
            ItemStack weapon = source.getWeaponItem();
            if (weapon == null) {
                return false;
            }
            return isImmuneToNonEnchantedAttack(source) || !weapon.is(CommonTags.Items.PICKAXES) && !weapon.is(CommonTags.Items.HAMMERS);
        }
        return false;
    }
}
