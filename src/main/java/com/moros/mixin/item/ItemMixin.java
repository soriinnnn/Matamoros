package com.moros.mixin.item;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moros.feature.equipment.tool.requirement.ToolRequirementHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Item.class)
public abstract class ItemMixin {
    @WrapMethod(method = "mineBlock")
    private boolean matamoros$wrapMineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity, Operation<Boolean> original) {
        Tool tool = stack.get(DataComponents.TOOL);
        if (tool == null) {
            return false;
        }
        if (!level.isClientSide && tool.damagePerBlock() > 0) {
            int wear = ToolRequirementHandler.getMiningWear(stack, state, level, pos);
            if (wear > 0) {
                stack.hurtAndBreak(wear, entity, EquipmentSlot.MAINHAND);
            }
        }
        return true;
    }
}
