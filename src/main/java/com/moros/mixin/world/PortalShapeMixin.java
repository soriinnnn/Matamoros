package com.moros.mixin.world;

import com.moros.feature.world.dimension.portal.VerticalPortalHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PortalShape.class)
public abstract class PortalShapeMixin {
    @Shadow @Final private LevelAccessor level;
    @Shadow @Nullable private BlockPos bottomLeft;

    @ModifyVariable(method = "createPortalBlocks", at = @At("STORE"), ordinal = 0)
    private BlockState matamoros$createPortalBlocks$assignDestination(BlockState state) {
        if (!(this.level instanceof Level)) {
            return state;
        }
        return VerticalPortalHandler.applyPortalProperties((Level) level, this.bottomLeft, state);
    }
}
