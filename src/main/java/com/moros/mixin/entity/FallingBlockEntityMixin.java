package com.moros.mixin.entity;

import com.moros.feature.workstation.anvil.durability.AnvilDurabilityManager;
import com.moros.feature.workstation.anvil.durability.AnvilFallingEntityAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin implements AnvilFallingEntityAccess {
    @Unique
    private int matamoros$anvilDurability = -1;

    @Override
    public int matamoros$getAnvilDurability() {
        return this.matamoros$anvilDurability;
    }

    @Override
    public void matamoros$setAnvilDurability(int durability) {
        this.matamoros$anvilDurability = durability;
    }

    @Inject(method = "fall", at = @At("RETURN"))
    private static void matamoros$fall(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<FallingBlockEntity> cir) {
        FallingBlockEntity entity = cir.getReturnValue();
        if (entity == null || level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!AnvilDurabilityManager.isAnvil(state)) {
            return;
        }
        int durability = AnvilDurabilityManager.getDurability(serverLevel, pos, state);
        ((AnvilFallingEntityAccess) entity).matamoros$setAnvilDurability(durability);
        AnvilDurabilityManager.removeDurability(serverLevel, pos);
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/FallingBlockEntity;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"))
    private ItemEntity matamoros$redirectSpawnAtLocation(FallingBlockEntity entity, ItemLike itemLike) {
        BlockState state = entity.getBlockState();
        if (this.matamoros$anvilDurability < 0 || !AnvilDurabilityManager.isAnvil(state)) {
            return entity.spawnAtLocation(itemLike);
        }
        if (AnvilDurabilityManager.isAdamantiumAnvil(state)) {
            return entity.spawnAtLocation(itemLike);
        }
        
        int maxDurability = AnvilDurabilityManager.getMaxDurability(state);
        ItemStack stack = new ItemStack(itemLike);
        int damage = Math.max(0, maxDurability - this.matamoros$anvilDurability);
        stack.set(DataComponents.MAX_STACK_SIZE, 1);
        stack.set(DataComponents.MAX_DAMAGE, maxDurability);
        stack.set(DataComponents.DAMAGE, damage);
        return entity.spawnAtLocation(stack);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$onAddAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        if (this.matamoros$anvilDurability >= 0) {
            tag.putInt("matamoros_anvil_durability", this.matamoros$anvilDurability);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$onReadAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("matamoros_anvil_durability")) {
            this.matamoros$anvilDurability = tag.getInt("matamoros_anvil_durability");
        }
    }
}
