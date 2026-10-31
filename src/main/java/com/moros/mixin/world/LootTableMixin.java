package com.moros.mixin.world;

import com.moros.equipment.item.filter.ModItemFilter;
import com.moros.equipment.quality.QualityGenerator;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LootTable.class)
public abstract class LootTableMixin {
    @ModifyVariable(method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V", at = @At("HEAD"), argsOnly = true)
    private Consumer<ItemStack> matamoros$getRandomItemsRaw(Consumer<ItemStack> original, LootContext context) {
        return stack -> {
            ItemStack replaced = ModItemFilter.replace(stack);
            if (!replaced.isEmpty()) {
                QualityGenerator.applyRandomQualityIfQualifiable(replaced, context.getRandom());
                original.accept(replaced);
            }
        };
    }
}
