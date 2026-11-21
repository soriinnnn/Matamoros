package com.moros.mixin.inventory;

import com.moros.feature.equipment.quality.ExperienceHelper;
import com.moros.feature.equipment.quality.ItemQuality;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {
    @Inject(method = "onTake", at = @At("HEAD"))
    private void matamoros$onTake(Player player, ItemStack stack, CallbackInfo ci) {
        if (player.level().isClientSide() || !ItemQuality.isQualifiable(stack)) {
            return;
        }
        ItemQuality quality = ItemQuality.getQuality(stack);
        int baseDamage = stack.getItem().components().getOrDefault(DataComponents.MAX_DAMAGE, 0);
        int cost = quality.calculateXpCost(baseDamage);
        int totalXp = ExperienceHelper.getPlayerTotalExperience(player);
        if (totalXp < cost) {
            ItemQuality.applyQuality(stack, ItemQuality.NORMAL);
            return;
        } 
        player.giveExperiencePoints(-cost);
    }
}
