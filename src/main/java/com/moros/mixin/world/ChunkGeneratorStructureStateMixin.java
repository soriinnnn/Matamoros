package com.moros.mixin.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moros.feature.world.structure.StructureRestrictionHandler;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkGeneratorStructureState.class)
public abstract class ChunkGeneratorStructureStateMixin {
    @WrapOperation(method = "generateRingPositions", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/placement/ConcentricRingsStructurePlacement;distance()I"))
    private int matamoros$generateRingPositions$overrideDistance(ConcentricRingsStructurePlacement instance, Operation<Integer> original, @Local(argsOnly = true) Holder<StructureSet> structureSet) {
        return StructureRestrictionHandler.getStrongholdRingDistance(structureSet, original.call(instance));
    }

    @WrapOperation(method = "generateRingPositions", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/placement/ConcentricRingsStructurePlacement;spread()I"))
    private int matamoros$generateRingPositions$overrideSpread(ConcentricRingsStructurePlacement instance, Operation<Integer> original, @Local(argsOnly = true) Holder<StructureSet> structureSet) {
        return StructureRestrictionHandler.getStrongholdRingSpread(structureSet, original.call(instance));
    }

    @WrapOperation(method = "generateRingPositions", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/placement/ConcentricRingsStructurePlacement;count()I"))
    private int matamoros$generateRingPositions$overrideCount(ConcentricRingsStructurePlacement instance, Operation<Integer> original, @Local(argsOnly = true) Holder<StructureSet> structureSet) {
        return StructureRestrictionHandler.getStrongholdRingCount(structureSet, original.call(instance));
    }

    @Inject(method = "generateRingPositions", at = @At("RETURN"), cancellable = true)
    private void matamoros$generateRingPositions$filterByMinCoordinate(Holder<StructureSet> structureSet, ConcentricRingsStructurePlacement placement, CallbackInfoReturnable<CompletableFuture<List<ChunkPos>>> cir) {
        if (!StructureRestrictionHandler.shouldRestrictStrongholds(structureSet)) {
            return;
        }
        cir.setReturnValue(cir.getReturnValue().thenApply(positions -> StructureRestrictionHandler.filterStrongholdRingPositions(structureSet, positions)));
    }
}
