package com.moros.mixin.world;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moros.feature.farming.crop.crop.CropBlightHandler;
import com.moros.feature.equipment.item.filter.ModItemFilter;
import com.moros.feature.equipment.quality.QualityGenerator;
import com.moros.feature.equipment.tool.requirement.ToolRequirementHandler;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LootTable.class)
public abstract class LootTableMixin {
    @WrapMethod(method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V")
    private void matamoros$getRandomItemsRaw(LootContext context, Consumer<ItemStack> output, Operation<Void> original) {
        if (context.hasParam(LootContextParams.BLOCK_STATE)) {
            BlockState state = context.getParam(LootContextParams.BLOCK_STATE);
            if (CropBlightHandler.isBlighted(state)) {
                return;
            }
            Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
            if (entity instanceof Player player && !player.isCreative()) {
                ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
                if (!ToolRequirementHandler.canHarvest(tool != null ? tool : ItemStack.EMPTY, state)) {
                    return;
                }
            }
        }
        original.call(context, (Consumer<ItemStack>) stack -> {
            ItemStack replaced = ModItemFilter.replace(stack);
            if (!replaced.isEmpty()) {
                QualityGenerator.applyRandomQualityIfQualifiable(replaced, context.getRandom());
                output.accept(replaced);
            }
        });
    }
}
