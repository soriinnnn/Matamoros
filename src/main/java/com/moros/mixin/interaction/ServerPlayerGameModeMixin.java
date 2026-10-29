package com.moros.mixin.interaction;

import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {
    @Redirect(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;isOnCooldown(Lnet/minecraft/world/item/Item;)Z"))
    private boolean matamoros$useItemOn(ItemCooldowns cooldowns, Item item) {
        if (item instanceof HoeItem) {
            return false;
        }
        return cooldowns.isOnCooldown(item);
    }
}
