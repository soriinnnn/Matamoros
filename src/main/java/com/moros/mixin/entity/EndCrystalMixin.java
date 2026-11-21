package com.moros.mixin.entity;

import com.moros.foundation.tag.ModTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndCrystal.class)
public abstract class EndCrystalMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void matamoros$onHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer()) {
            return;
        }
        ItemStack weapon = source.getWeaponItem();
        if (weapon != null && weapon.is(ModTags.Items.CAN_DESTROY_END_CRYSTALS)) {
            return;
        }
        cir.setReturnValue(false);
    }
}
