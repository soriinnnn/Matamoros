package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.milk.MilkHelper;
import com.moros.core.entity.milk.MilkTimerAccess;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MushroomCow.class)
public abstract class MushroomCowMixin {
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        MushroomCow mob = (MushroomCow) (Object) this;
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.BOWL) || mob.isBaby() || player.isCreative()) {
            return;
        }
        if (mob.level().isClientSide()) {
            cir.setReturnValue(InteractionResult.SUCCESS);
            return;
        }

        MilkTimerAccess access = (MilkTimerAccess) mob;
        long currentTimer = access.matamoros$getMilkTimer();
        
        long gameTime = mob.level().getGameTime();
        int maxCooldown = ModConfig.get().animals.milk.cowCooldownTicks;
        int bowlCooldown = ModConfig.get().animals.milk.bowlCooldownTicks;
        if (!MilkHelper.hasMilk(currentTimer, gameTime, bowlCooldown, maxCooldown)) {
            MilkHelper.playRefusalSound(mob);
            cir.setReturnValue(InteractionResult.sidedSuccess(false));
            return;
        }
        access.matamoros$setMilkTimer(MilkHelper.calculateNextTimer(currentTimer, gameTime, bowlCooldown));
    }
}
