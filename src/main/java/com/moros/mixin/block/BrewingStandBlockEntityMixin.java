package com.moros.mixin.block;

import com.moros.core.registry.ModItems;
import com.moros.feature.workstation.brewing.BrewingCatchUpAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingStandBlockEntityMixin implements BrewingCatchUpAccess {
    @Shadow
    int brewTime;

    @Shadow
    int fuel;

    @Override
    public int matamoros$getBrewTime() {
        return this.brewTime;
    }

    @Override
    public int matamoros$getFuel() {
        return this.fuel;
    }

    @Override
    public boolean matamoros$isBrewing() {
        return this.brewTime > 0;
    }

    @Override
    public int matamoros$fastForward(int ticks) {
        int forward = Math.min(ticks, this.brewTime - 1);
        if (forward <= 0) {
            return 0;
        }
        this.brewTime -= forward;
        return forward;
    }

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void matamoros$canPlaceItem(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot >= 0 && slot <= 2 && (stack.is(ModItems.MILK_BOTTLE) || stack.is(ModItems.SPLASH_MILK_BOTTLE) || stack.is(ModItems.LINGERING_MILK_BOTTLE))) {
            cir.setReturnValue(true);
        }
    }
}
