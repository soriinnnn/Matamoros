package com.moros.mixin.recipe;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SimpleCookingSerializer.class)
public abstract class SimpleCookingSerializerMixin {
    @Redirect(method = "*", at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/ItemStack;STRICT_SINGLE_ITEM_CODEC:Lcom/mojang/serialization/Codec;", opcode = Opcodes.GETSTATIC))
    private static Codec<ItemStack> matamoros$redirectResultCodec() {
        return ItemStack.CODEC;
    }
}
