package com.moros.monster.util;

import com.moros.core.tag.ModTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;

public final class MobDamageHelper {
    private MobDamageHelper() {}

    public static boolean isImmuneToNonEnchantedAttack(DamageSource source) {
        if (source.isCreativePlayer() || !source.is(ModTags.DamageTypes.BLOCKED_UNLESS_ENCHANTED)) {
            return false;
        }
        ItemStack weapon = source.getWeaponItem();
        return weapon == null || !weapon.isEnchanted();
    }
}
