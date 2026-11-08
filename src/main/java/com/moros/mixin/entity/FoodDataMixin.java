package com.moros.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.player.attribute.FoodDataOwnerAccess;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FoodData.class)
public abstract class FoodDataMixin implements FoodDataOwnerAccess {
    @Shadow
    private int foodLevel;

    @Shadow
    private float saturationLevel;

    @Shadow
    public abstract void setFoodLevel(int i);

    @Unique
    private int matamoros$maxFood = 20;

    @Override
    public int matamoros$getMaxFood() {
        return this.matamoros$maxFood;
    }

    @Override
    public void matamoros$setMaxFood(int maxFood) {
        this.matamoros$maxFood = maxFood;
        if (this.foodLevel > maxFood) {
            this.setFoodLevel(maxFood);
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

    @Inject(method = "needsFood", at = @At("HEAD"), cancellable = true)
    private void matamoros$needsFood(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(this.foodLevel < this.matamoros$maxFood);
    }

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void matamoros$add(int food, float saturation, CallbackInfo ci) {
        this.foodLevel = Mth.clamp(food + this.foodLevel, 0, this.matamoros$maxFood);
        this.saturationLevel = Mth.clamp(saturation + this.saturationLevel, 0.0F, this.matamoros$maxFood);
        ci.cancel();
    }

    @Inject(method = "setFoodLevel", at = @At("HEAD"), cancellable = true)
    private void matamoros$setFoodLevel(int foodLevel, CallbackInfo ci) {
        this.foodLevel = Math.min(foodLevel, this.matamoros$maxFood);
        this.saturationLevel = Math.min(this.saturationLevel, this.matamoros$maxFood);
        ci.cancel();
    }

    @Inject(method = "setSaturation", at = @At("HEAD"), cancellable = true)
    private void matamoros$setSaturation(float saturation, CallbackInfo ci) {
        this.saturationLevel = Math.clamp(saturation, 0.0F, this.matamoros$maxFood);
        ci.cancel();
    }
}
