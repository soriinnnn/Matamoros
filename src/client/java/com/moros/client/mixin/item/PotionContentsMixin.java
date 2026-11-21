package com.moros.client.mixin.item;

import com.moros.foundation.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(PotionContents.class)
public abstract class PotionContentsMixin {
    @Inject(method = "addPotionTooltip(Ljava/lang/Iterable;Ljava/util/function/Consumer;FF)V", at = @At("TAIL"))
    private static void matamoros$addPotionTooltip$corrosion(Iterable<MobEffectInstance> effects, Consumer<Component> tooltipAdder, float durationFactor, float tickRate, CallbackInfo ci) {
        boolean hasModifiers = false;
        MobEffectInstance corrosionEffect = null;
        for (MobEffectInstance effect : effects) {
            if (!hasModifiers) {
                boolean[] found = {false};
                effect.getEffect().value().createModifiers(effect.getAmplifier(), (attribute, modifier) -> found[0] = true);
                hasModifiers = found[0];
            }
            if (effect.is(ModEffects.CORROSION)) {
                corrosionEffect = effect;
            }
        }
        if (corrosionEffect == null) {
            return;
        }
        if (!hasModifiers) {
            tooltipAdder.accept(CommonComponents.EMPTY);
            tooltipAdder.accept(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));
        }
        String key = corrosionEffect.getAmplifier() > 0 ? "tooltip.matamoros.corrosion_effect_strong" : "tooltip.matamoros.corrosion_effect";
        tooltipAdder.accept(Component.translatable(key).withStyle(ChatFormatting.RED));
    }
}
