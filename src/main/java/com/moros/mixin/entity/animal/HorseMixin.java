package com.moros.mixin.entity.animal;

import com.moros.core.config.ModConfig;
import com.moros.feature.animal.tame.TamingHandler;
import java.util.Objects;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Horse.class)
public abstract class HorseMixin {
    @Inject(method = "randomizeAttributes", at = @At("TAIL"))
    private void matamoros$randomizeAttributes(RandomSource random, CallbackInfo ci) {
        Horse horse = (Horse) (Object) this;
        double minHealth = ModConfig.get().animals.stats.horseMinHealth;
        double maxHealth = ModConfig.get().animals.stats.horseMaxHealth;
        double range = Math.max(0.0D, maxHealth - minHealth);
        double health = minHealth + (range > 0.0D ? (double) random.nextInt((int) range + 1) : 0.0D);
        Objects.requireNonNull(horse.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(health);
        horse.setHealth((float) health);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        InteractionResult result = TamingHandler.handleMountableInteract((Horse) (Object) this, player, hand);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
