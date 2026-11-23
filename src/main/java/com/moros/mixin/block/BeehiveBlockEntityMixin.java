package com.moros.mixin.block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.feature.farming.beehive.BeeDataCatchUpAccess;
import com.moros.feature.farming.beehive.BeehiveCatchUpAccess;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BeehiveBlockEntity.class)
public abstract class BeehiveBlockEntityMixin implements BeehiveCatchUpAccess {
    @Shadow @Final
    private List<?> stored;

    @Override
    public void matamoros$fastForward(int ticks) {
        for (Object bee : this.stored) {
            ((BeeDataCatchUpAccess) bee).matamoros$addTicks(ticks);
        }
    }

    @WrapOperation(method = "tickOccupants", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BeehiveBlockEntity;releaseOccupant(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BeehiveBlockEntity$Occupant;Ljava/util/List;Lnet/minecraft/world/level/block/entity/BeehiveBlockEntity$BeeReleaseStatus;Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean matamoros$tickOccupants$releaseOccupantWithFreshState(Level level, BlockPos blockPos, BlockState blockState, BeehiveBlockEntity.Occupant occupant, List<Entity> list, BeehiveBlockEntity.BeeReleaseStatus status, BlockPos flowerPos, Operation<Boolean> original) {
        return original.call(level, blockPos, level.getBlockState(blockPos), occupant, list, status, flowerPos);
    }
}
