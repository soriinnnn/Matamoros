package com.moros.mixin.item;

import com.moros.feature.equipment.durability.ArmorDecayHandler;
import com.moros.feature.equipment.trait.LeatherTraits;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "addModifierTooltip", at = @At("HEAD"), cancellable = true)
    private void matamoros$addModifierTooltip(Consumer<Component> tooltipAdder, Player player, Holder<Attribute> attribute, AttributeModifier modifier, CallbackInfo ci) {
        if (!attribute.equals(Attributes.ARMOR) || modifier.operation() != AttributeModifier.Operation.ADD_VALUE) {
            return;
        }
        ItemStack stack = (ItemStack) (Object) this;
        if (!stack.isDamageableItem()) {
            return;
        }
        int maxDamage = stack.getMaxDamage();
        if (maxDamage <= 0) {
            return;
        }
        double base = modifier.amount();
        if (base <= 0.0D) {
            return;
        }
        int currentDamage = stack.getDamageValue();
        double actual = base * ArmorDecayHandler.calculateProtectionRatio(maxDamage, currentDamage);
        String actualFormatted = ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(actual);
        String baseFormatted = ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(base);
        MutableComponent text = Component.translatable(attribute.value().getDescriptionId())
                .append(": " + actualFormatted + "/" + baseFormatted)
                .withStyle(ChatFormatting.BLUE);
        tooltipAdder.accept(text);
        ci.cancel();
    }

    @Inject(method = "getTooltipLines", at = @At("RETURN"))
    private void matamoros$getTooltipLines(Item.TooltipContext context, Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable<List<Component>> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.getItem() instanceof ArmorItem armorItem) {
            LeatherTraits.appendArmorHoverText(stack, armorItem.getMaterial(), cir.getReturnValue());
        }
    }
}
