package com.moros.mixin.entity.animal;

import com.moros.config.ModConfig;
import com.moros.feature.farming.milk.milking.MilkingHandler;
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
        if (mob.isBaby() ||!stack.is(Items.BOWL)) {
            return;
        }
        if (mob.level().isClientSide()) {
            cir.setReturnValue(InteractionResult.SUCCESS);
            return;
        }

        int maxCooldown = ModConfig.get().animals.milk.cowCooldownTicks;
        int bowlCooldown = Math.round(maxCooldown * 0.25F);
        if (!MilkingHandler.tryConsumeCooldown(mob, player, bowlCooldown, maxCooldown)) {
            cir.setReturnValue(InteractionResult.CONSUME);
        }
    }
}
