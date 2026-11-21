package com.moros.mixin.world;

import com.moros.feature.world.dimension.portal.PortalDestination;
import com.moros.feature.world.dimension.portal.PortalOrigin;
import com.moros.feature.world.dimension.portal.PortalStateProperties;
import com.moros.feature.world.dimension.portal.VerticalPortalHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.DimensionTransition;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetherPortalBlock.class)
public abstract class NetherPortalBlockMixin extends Block {
    public NetherPortalBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Shadow @Nullable
    private DimensionTransition getExitPortal(ServerLevel serverLevel, Entity entity, BlockPos blockPos, BlockPos blockPos2, boolean bl, WorldBorder worldBorder) {
        throw new AssertionError();
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void matamoros$init$defaultState(BlockBehaviour.Properties properties, CallbackInfo ci) {
        this.registerDefaultState(this.defaultBlockState().setValue(PortalStateProperties.ORIGIN, PortalOrigin.OVERWORLD).setValue(PortalStateProperties.DESTINATION, PortalDestination.UNDERWORLD));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void matamoros$createBlockStateDefinition$appendProperties(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(PortalStateProperties.ORIGIN, PortalStateProperties.DESTINATION);
    }

    @Inject(method = "getPortalDestination", at = @At("HEAD"), cancellable = true)
    private void matamoros$getPortalDestination$resolveDestination(ServerLevel serverLevel, Entity entity, BlockPos blockPos, CallbackInfoReturnable<DimensionTransition> cir) {
        DimensionTransition transition = VerticalPortalHandler.getDimensionTransition(serverLevel, entity, blockPos, this::getExitPortal);
        cir.setReturnValue(transition);
    }
}
