package com.moros.mixin.entity.monster;

import com.moros.Matamoros;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Shulker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Shulker.class)
public abstract class ShulkerMixin {
    @Unique
    private static final double COVERED_ARMOR_BONUS = 10.0;
    @Unique
    private static final ResourceLocation COVERED_TOUGHNESS_MODIFIER_ID = Matamoros.id("covered_toughness");
    @Unique
    private static final AttributeModifier COVERED_TOUGHNESS_MODIFIER = new AttributeModifier(COVERED_TOUGHNESS_MODIFIER_ID, 4.0, AttributeModifier.Operation.ADD_VALUE);

    @ModifyArg(method = "setRawPeekAmount", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;addPermanentModifier(Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)V"))
    private AttributeModifier matamoros$setRawPeekAmount$scaleCoveredArmor(AttributeModifier original) {
        return new AttributeModifier(original.id(), COVERED_ARMOR_BONUS, original.operation());
    }

    @Inject(method = "setRawPeekAmount", at = @At("TAIL"))
    private void matamoros$setRawPeekAmount$updateCoveredToughness(int peek, CallbackInfo ci) {
        Shulker shulker = (Shulker) (Object) this;
        if (shulker.level().isClientSide()) {
            return;
        }
        AttributeInstance toughness = shulker.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (toughness == null) {
            return;
        }
        toughness.removeModifier(COVERED_TOUGHNESS_MODIFIER_ID);
        if (peek == 0) {
            toughness.addPermanentModifier(COVERED_TOUGHNESS_MODIFIER);
        }
    }
}
