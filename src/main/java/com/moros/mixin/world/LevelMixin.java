package com.moros.mixin.world;

import com.moros.feature.entity.monster.goal.BreakBlockGoal;
import com.moros.feature.entity.monster.util.BlockTarget;
import com.moros.feature.entity.monster.util.MiningEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Shadow
    public abstract boolean isClientSide();

    @Shadow
    public abstract ResourceKey<Level> dimension();

    @Shadow
    public abstract void destroyBlockProgress(int breakerId, BlockPos pos, int progress);

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("RETURN"))
    private void matamoros$onSetBlock(BlockPos pos, BlockState state, int flags, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir) {
        if (this.isClientSide() || !cir.getReturnValueZ()) {
            return;
        }
        if (BreakBlockGoal.MINING_PROGRESS.isEmpty()) {
            return;
        }
        MiningEntry entry = BreakBlockGoal.MINING_PROGRESS.remove(new BlockTarget(this.dimension(), pos));
        if (entry != null && entry.getLastContributorId() != -1) {
            this.destroyBlockProgress(entry.getLastContributorId(), pos, -1);
        }
    }
}
