package com.moros.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.player.attribute.FoodDataOwnerAccess;
import com.moros.player.attribute.PlayerAttributeHandler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FoodData.class)
public class FoodDataMixin implements FoodDataOwnerAccess {
    @Shadow
    private int foodLevel;

    @Shadow
    private float saturationLevel;

    @Unique
    private Player matamoros$player;

    @Override
    public void matamoros$setPlayer(Player player) {
        this.matamoros$player = player;
    }

    @Override
    public Player matamoros$getPlayer() {
        return this.matamoros$player;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void matamoros$tick(Player player, CallbackInfo ci) {
        int maxFood = PlayerAttributeHandler.getMaxFoodLevel(player);
        if (this.foodLevel > maxFood) {
            this.foodLevel = maxFood;
        }
        if (this.saturationLevel > this.foodLevel) {
            this.saturationLevel = this.foodLevel;
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean matamoros$disableVanillaRegen(GameRules instance, GameRules.Key<GameRules.BooleanValue> key, Operation<Boolean> original, Player player) {
        if (player.level().getDifficulty() == Difficulty.PEACEFUL) {
            return original.call(instance, key);
        }
        return false;
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getHealth()F"))
    private float matamoros$alwaysStarve(Player instance, Operation<Float> original) {
        if (instance.level().getDifficulty() == Difficulty.PEACEFUL) {
            return original.call(instance);
        }
        return 20.0F;
    }

    @ModifyConstant(method = "add", constant = @Constant(intValue = 20))
    private int matamoros$add(int constant) {
        if (this.matamoros$player != null) {
            return PlayerAttributeHandler.getMaxFoodLevel(this.matamoros$player);
        }
        return constant;
    }

    @Inject(method = "needsFood", at = @At("HEAD"), cancellable = true)
    private void matamoros$needsFood(CallbackInfoReturnable<Boolean> cir) {
        if (this.matamoros$player != null) {
            cir.setReturnValue(this.foodLevel < PlayerAttributeHandler.getMaxFoodLevel(this.matamoros$player));
        }
    }
}
