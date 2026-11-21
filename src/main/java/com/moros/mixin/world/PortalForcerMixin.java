package com.moros.mixin.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moros.feature.world.dimension.portal.VerticalPortalHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalForcer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

@Mixin(PortalForcer.class)
public abstract class PortalForcerMixin {
    @Shadow @Final private ServerLevel level;

    @WrapOperation(method = "findClosestPortalPosition", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;min(Ljava/util/Comparator;)Ljava/util/Optional;"))
    private Optional<BlockPos> matamoros$findClosestPortalPosition$filterByDestination(Stream<BlockPos> instance, Comparator<? super BlockPos> comparator, Operation<Optional<BlockPos>> original) {
        return original.call(instance.filter(pos -> VerticalPortalHandler.isValidDestinationPortal(this.level.getBlockState(pos))), comparator);
    }

    @WrapOperation(method = "createPortal", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I"))
    private int matamoros$createPortal$allowBottomFallbackY(int minBuildY, int vanillaMinY, Operation<Integer> original) {
        return minBuildY;
    }

    @WrapOperation(method = "createPortal", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", ordinal = 1))
    private boolean matamoros$createPortal$assignDestination(ServerLevel instance, BlockPos pos, BlockState state, int flags, Operation<Boolean> original, @Local(ordinal = 1) BlockPos basePos) {
        return original.call(instance, pos, VerticalPortalHandler.applyPortalProperties(instance, basePos, state), flags);
    }
}
