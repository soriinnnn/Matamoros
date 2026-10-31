package com.moros.equipment.durability;

import com.moros.Matamoros;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public final class ArmorDecayHandler
{
    private ArmorDecayHandler() {}

    private static final ResourceLocation ARMOR_DECAY_MODIFIER_ID = Matamoros.id("armor_decay");

    public static double calculateProtectionRatio(int maxDamage, int currentDamage) {
        if (maxDamage <= 0) {
            return 1.0D;
        }
        double r = Math.max(0.0D, (double) (maxDamage - currentDamage) / (double) maxDamage);
        if (r >= 0.75D) {
            return 1.0D;
        }
        if (r >= 0.25D) {
            return 0.50D + (r - 0.25D);
        }
        return 2.0D * r;
    }

    public static void updateArmorDecay(LivingEntity entity) {
        AttributeInstance armorInstance = entity.getAttribute(Attributes.ARMOR);
        if (armorInstance == null) {
            return;
        }
        double maxProtection = 0.0D;
        double actualProtection = 0.0D;
        boolean hasArmor = false;
        for (ItemStack stack : entity.getArmorAndBodyArmorSlots()) {
            if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem item)) {
                continue;
            }
            hasArmor = true;
            double baseProtection = item.getDefense();
            int maxDamage = stack.getMaxDamage();
            int currentDamage = stack.getDamageValue();
            maxProtection += baseProtection;
            actualProtection += baseProtection * calculateProtectionRatio(maxDamage, currentDamage);
        }
        if (!hasArmor || actualProtection >= maxProtection) {
            armorInstance.removeModifier(ARMOR_DECAY_MODIFIER_ID);
            return;
        }
        double penalty = actualProtection - maxProtection;
        armorInstance.addOrUpdateTransientModifier(new AttributeModifier(ARMOR_DECAY_MODIFIER_ID, penalty, AttributeModifier.Operation.ADD_VALUE));
    }
}
