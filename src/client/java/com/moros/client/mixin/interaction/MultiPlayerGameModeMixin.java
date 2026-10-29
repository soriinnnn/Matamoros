package com.moros.client.mixin.interaction;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
    @Redirect(method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;isOnCooldown(Lnet/minecraft/world/item/Item;)Z"))
    private boolean matamoros$performUseItemOn(ItemCooldowns cooldowns, Item item) {
        if (item instanceof HoeItem) {
            return false;
        }
        return cooldowns.isOnCooldown(item);
    }
}
