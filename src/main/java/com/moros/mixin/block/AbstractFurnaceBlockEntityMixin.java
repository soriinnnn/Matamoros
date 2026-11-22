package com.moros.mixin.block;

import com.moros.feature.workstation.furnace.FurnaceCatchUpAccess;
import com.moros.feature.workstation.furnace.FurnaceHandler;
import com.moros.feature.workstation.furnace.heat.FurnaceHeatAccess;
import com.moros.feature.workstation.furnace.heat.FurnaceHeatManager;
import com.moros.feature.workstation.furnace.tier.FurnaceTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin extends BlockEntity implements FurnaceHeatAccess, FurnaceCatchUpAccess {
    @Shadow int litTime;
    @Shadow int cookingProgress;
    @Shadow int cookingTotalTime;
    @Shadow protected NonNullList<ItemStack> items;

    @Unique
    private int matamoros$currentFuelHeatLevel = FurnaceHeatManager.NO_HEAT;

    protected AbstractFurnaceBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int matamoros$getActiveFuelHeatLevel() {
        return this.matamoros$currentFuelHeatLevel;
    }

    @Override
    public boolean matamoros$isLit() {
        return this.litTime > 0;
    }

    @Override
    public int matamoros$getLitTime() {
        return this.litTime;
    }

    @Override
    public int matamoros$getCookingProgress() {
        return this.cookingProgress;
    }

    @Override
    public int matamoros$getCookingTotalTime() {
        return this.cookingTotalTime;
    }

    @Override
    public int matamoros$fastForward(int ticks) {
        if (this.cookingProgress <= 0) {
            return 0;
        }
        int remaining = Math.min(this.litTime, this.cookingTotalTime - this.cookingProgress);
        int forward = Math.min(ticks, remaining - 1);
        if (forward <= 0) {
            return 0;
        }
        this.litTime -= forward;
        this.cookingProgress += forward;
        return forward;
    }

    @Inject(method = "canBurn", at = @At("HEAD"), cancellable = true)
    private static void matamoros$canBurn(RegistryAccess registryAccess, @Nullable RecipeHolder<?> recipeHolder, NonNullList<ItemStack> slots, int maxStackSize, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(FurnaceHandler.canBurn(registryAccess, recipeHolder, slots, maxStackSize));
    }

    @Inject(method = "burn", at = @At("HEAD"), cancellable = true)
    private static void matamoros$burn(RegistryAccess registryAccess, @Nullable RecipeHolder<?> recipeHolder, NonNullList<ItemStack> slots, int maxStackSize, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(FurnaceHandler.burn(registryAccess, recipeHolder, slots));
    }

    @Inject(method = "getBurnDuration", at = @At("HEAD"), cancellable = true)
    private void matamoros$getBurnDuration(ItemStack fuel, CallbackInfoReturnable<Integer> cir) {
        BlockState state = this.getBlockState();
        FurnaceTier tier = FurnaceTier.of(state.getBlock());
        ItemStack input = this.items.get(FurnaceHandler.INPUT_SLOT);
        int burnDuration = FurnaceHeatManager.getBurnDuration(tier, input, fuel); 
        if (burnDuration <= 0) {
            cir.setReturnValue(0);
            return;
        }
        this.matamoros$currentFuelHeatLevel = FurnaceHeatManager.getFuelHeatLevel(fuel);
        cir.setReturnValue(burnDuration);
    }

    @Inject(method = "getTotalCookTime", at = @At("RETURN"), cancellable = true)
    private static void matamoros$getTotalCookTime(Level level, AbstractFurnaceBlockEntity furnace, CallbackInfoReturnable<Integer> cir) {
        BlockState state = furnace.getBlockState();
        FurnaceTier tier = FurnaceTier.of(state.getBlock());
        cir.setReturnValue(tier.getCookTime(cir.getReturnValueI()));
    }

    @Inject(method = "serverTick", at = @At("TAIL"))
    private static void matamoros$serverTick(Level level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity blockEntity, CallbackInfo ci) {
        AbstractFurnaceBlockEntityMixin furnace = (AbstractFurnaceBlockEntityMixin) (Object) blockEntity;
        if (furnace == null) {
            return;
        }
        if (furnace.litTime <= 0) {
            furnace.matamoros$currentFuelHeatLevel = FurnaceHeatManager.NO_HEAT;
            return;
        }
        ItemStack input = furnace.items.get(FurnaceHandler.INPUT_SLOT);
        if (input.isEmpty()) {
            return;
        }
        FurnaceTier tier = FurnaceTier.of(state.getBlock());
        int activeHeat = furnace.matamoros$currentFuelHeatLevel;
        if (!FurnaceHeatManager.canSmelt(tier, input, activeHeat)) {
            furnace.cookingProgress = 0;
        }
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void matamoros$saveAdditional(CompoundTag tag, HolderLookup.Provider provider, CallbackInfo ci) {
        tag.putInt("MatamorosFuelHeat", this.matamoros$currentFuelHeatLevel);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void matamoros$loadAdditional(CompoundTag tag, HolderLookup.Provider provider, CallbackInfo ci) {
        this.matamoros$currentFuelHeatLevel = tag.contains("MatamorosFuelHeat") ? tag.getInt("MatamorosFuelHeat") : FurnaceHeatManager.NO_HEAT;
    }
}
