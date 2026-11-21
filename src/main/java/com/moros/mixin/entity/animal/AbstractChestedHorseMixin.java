package com.moros.mixin.entity.animal;

import com.moros.feature.entity.animal.attribute.AnimalAttributeHandler;
import com.moros.feature.entity.animal.tame.TamingHandler;
import com.moros.config.AnimalsConfig;
import com.moros.config.ModConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        AbstractChestedHorse mob = (AbstractChestedHorse) (Object) this;
        if (!(mob instanceof Donkey) && !(mob instanceof Mule) && !(mob instanceof Llama llama && !llama.isTraderLlama())) {
            return;
        }
        InteractionResult result = TamingHandler.handleMountableInteract(mob, player, hand);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method = "randomizeAttributes", at = @At("TAIL"))
    private void matamoros$randomizeAttributes(RandomSource random, CallbackInfo ci) {
        AbstractChestedHorse mob = (AbstractChestedHorse) (Object) this;
        if (!(mob instanceof Donkey) && !(mob instanceof Mule)) {
            return;
        }
        AnimalsConfig.AnimalStats stats = ModConfig.get().animals.stats;
        AnimalAttributeHandler.randomizeHealth(mob, random, stats.donkeyMinHealth, stats.donkeyMaxHealth);
    }
}
