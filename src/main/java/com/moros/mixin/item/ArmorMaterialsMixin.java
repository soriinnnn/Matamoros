package com.moros.mixin.item;

import java.util.function.Supplier;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(ArmorMaterials.class)
public abstract class ArmorMaterialsMixin {
    @ModifyArgs(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorMaterials;register(Ljava/lang/String;Ljava/util/EnumMap;ILnet/minecraft/core/Holder;FFLjava/util/function/Supplier;)Lnet/minecraft/core/Holder;"))
    private static void matamoros$clinit$modifyRepairIngredient(Args args) {
        String id = args.get(0);
        if ("iron".equals(id) || "chainmail".equals(id)) {
            args.set(6, (Supplier<Ingredient>) () -> Ingredient.of(Items.IRON_NUGGET));
        } 
        else if ("gold".equals(id)) {
            args.set(6, (Supplier<Ingredient>) () -> Ingredient.of(Items.GOLD_NUGGET));
        } 
        else if ("leather".equals(id)) {
            args.set(6, (Supplier<Ingredient>) () -> Ingredient.EMPTY);
        }
    }

    @ModifyArgs(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorMaterials;register(Ljava/lang/String;Ljava/util/EnumMap;ILnet/minecraft/core/Holder;FFLjava/util/function/Supplier;Ljava/util/List;)Lnet/minecraft/core/Holder;"))
    private static void matamoros$clinit$modifyRepairIngredientWithLayers(Args args) {
        String id = args.get(0);
        if ("iron".equals(id) || "chainmail".equals(id)) {
            args.set(6, (Supplier<Ingredient>) () -> Ingredient.of(Items.IRON_NUGGET));
        } 
        else if ("gold".equals(id)) {
            args.set(6, (Supplier<Ingredient>) () -> Ingredient.of(Items.GOLD_NUGGET));
        } 
        else if ("leather".equals(id)) {
            args.set(6, (Supplier<Ingredient>) () -> Ingredient.EMPTY);
        }
    }
}
