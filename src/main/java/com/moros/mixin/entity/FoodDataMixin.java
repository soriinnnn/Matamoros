package com.moros.mixin.entity;

import com.moros.equipment.trait.MithrilTraits;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public class FoodDataMixin {
    @Shadow
    private int tickTimer;
    
    @Shadow
    private int foodLevel;

    @Inject(method = "tick", at = @At("HEAD"))
    private void matamoros$tick(Player player, CallbackInfo ci) {
        if (player.level().isClientSide() || !player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)) {
            return;
        }
        if (player.isHurt() && MithrilTraits.canAccelerateRegen(player, this.foodLevel)) {
            this.tickTimer++;
        }
    }
}
