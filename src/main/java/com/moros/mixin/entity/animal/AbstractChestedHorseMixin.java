package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.core.entity.tame.TameHelper;
import java.util.Objects;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractChestedHorse.class)
public abstract class AbstractChestedHorseMixin {
    @Inject(method = "randomizeAttributes", at = @At("TAIL"))
    private void matamoros$randomizeAttributes(RandomSource random, CallbackInfo ci) {
        AbstractChestedHorse mob = (AbstractChestedHorse) (Object) this;
        if (mob instanceof Donkey || mob instanceof Mule) {
            double minHealth = ModConfig.get().animals.stats.donkeyMinHealth;
            double maxHealth = ModConfig.get().animals.stats.donkeyMaxHealth;
            double range = Math.max(0.0D, maxHealth - minHealth);
            double health = minHealth + (range > 0.0D ? (double) random.nextInt((int) range + 1) : 0.0D);
            Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(health);
            mob.setHealth((float) health);
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        AbstractChestedHorse mob = (AbstractChestedHorse) (Object) this;
        if (TameHelper.shouldPassToOffhand(mob, player, hand)) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }
        if (!(mob instanceof Donkey) && !(mob instanceof Mule) && !(mob instanceof Llama llama && !llama.isTraderLlama())) {
            return;
        }
        InteractionResult tameResult = TameHelper.tryTame(mob, player, hand);
        if (tameResult.consumesAction()) {
            cir.setReturnValue(tameResult);
            return;
        }
        if (!TameHelper.isTamed(mob)) {
            cir.setReturnValue(InteractionResult.sidedSuccess(mob.level().isClientSide()));
        }
    }
}
