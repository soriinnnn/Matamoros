package com.moros.mixin.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Lifecycle;
import com.moros.feature.world.dimension.ModDimensions;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;
import java.util.Map;

@Mixin(WorldDimensions.class)
public abstract class WorldDimensionsMixin {
    @Shadow @Final
    private Map<ResourceKey<LevelStem>, LevelStem> dimensions;

    @Inject(method = "checkStability", at = @At("HEAD"), cancellable = true)
    private static void matamoros$checkStability$markUnderworldStable(ResourceKey<LevelStem> key, LevelStem stem, CallbackInfoReturnable<Lifecycle> cir) {
        if (ModDimensions.UNDERWORLD_LEVEL_STEM.equals(key)) {
            cir.setReturnValue(Lifecycle.stable());
        }
    }

    @WrapOperation(method = "bake", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
    private int matamoros$bake$excludeUnderworldFromDimensionCount(List<?> list, Operation<Integer> original, @Local(argsOnly = true) Registry<LevelStem> registry) {
        int size = original.call(list);
        boolean hasUnderworld = registry.containsKey(ModDimensions.UNDERWORLD_LEVEL_STEM) || this.dimensions.get(ModDimensions.UNDERWORLD_LEVEL_STEM) != null;
        return hasUnderworld ? size - 1 : size;
    }
}
