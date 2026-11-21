package com.moros.feature.workstation.grindstone;

import com.moros.config.ModConfig;
import com.moros.foundation.tag.ModTags;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;

public final class DisenchantingHelper {
    private DisenchantingHelper() {}

    public static boolean isDisenchantableMaterial(ItemStack stack) {
        return stack.is(ModTags.Items.DISENCHANTABLE_MATERIALS);
    }

    public static void onUseGrindstone(Level level, BlockPos pos, int xpReward) {
        if (level instanceof ServerLevel serverLevel) {
            ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), xpReward);
        }
        level.levelEvent(LevelEvent.SOUND_GRINDSTONE_USED, pos, 0);
    }
    
    public static int getXpRewardFromMaterial(ItemStack stack) {
        return ModConfig.get().grindstone.materials.getMaterialXp(stack);
    }

    public static int getXpRewardFromEnchantment(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        int total = 0;
        ItemEnchantments itemEnchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantments.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            int level = entry.getIntValue();
            if (!holder.is(EnchantmentTags.CURSE)) {
                total += DisenchantingHelper.getEnchantmentXpReward(holder, level);
            }
        }
        return total;
    }

    public static int getEnchantmentXpReward(Holder<Enchantment> holder, int level) {
        if (holder.is(ModTags.Enchantments.UNIQUE_ENCHANTMENTS)) {
            return ModConfig.get().grindstone.disenchant.uniqueEnchantment;
        }
        return switch (level) {
            case 1 -> ModConfig.get().grindstone.disenchant.level1;
            case 2 -> ModConfig.get().grindstone.disenchant.level2;
            case 3 -> ModConfig.get().grindstone.disenchant.level3;
            case 4 -> ModConfig.get().grindstone.disenchant.level4;
            default -> ModConfig.get().grindstone.disenchant.level5;
        };
    }
}
