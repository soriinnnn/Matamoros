package com.moros.mixin.item;

import com.moros.config.ModConfig;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DiggerItem.class)
public abstract class DiggerItemMixin {
    @Inject(method = "postHurtEnemy", at = @At("HEAD"), cancellable = true)
    private void matamoros$postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker, CallbackInfo ci) {
        if (stack.is(ConventionalItemTags.MINING_TOOL_TOOLS) && !stack.is(ConventionalItemTags.MELEE_WEAPON_TOOLS)) {
            int cost = ModConfig.get().tools.combat.incorrectToolDurabilityPenalty;
            stack.hurtAndBreak(cost, attacker, EquipmentSlot.MAINHAND);
            ci.cancel();
        }
    }
}
