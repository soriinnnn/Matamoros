package com.moros.client.mixin.renderer;

import com.moros.feature.world.dimension.portal.PortalDestination;
import com.moros.feature.world.dimension.portal.PortalOrigin;
import com.moros.feature.world.dimension.portal.PortalStateProperties;
import com.moros.feature.world.dimension.portal.VerticalPortalHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.PortalParticle;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PortalParticle.class)
public abstract class PortalParticleMixin extends TextureSheetParticle {
    protected PortalParticleMixin(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void matamoros$init$applyPortalColor(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, CallbackInfo ci) {
        BlockState state = level.getBlockState(BlockPos.containing(x, y, z));
        float brightness = this.bCol;
        if (isRedPortal(state)) {
            this.rCol = brightness;
            this.gCol = brightness * 0.2F;
            this.bCol = brightness * 0.2F;
        }
        else if (isBluePortal(state)) {
            this.rCol = brightness * 0.2F;
            this.gCol = brightness * 0.7F;
            this.bCol = brightness;
        }
    }

    @Unique
    private static boolean isRedPortal(BlockState state) {
        if (!state.hasProperty(PortalStateProperties.ORIGIN) || !state.hasProperty(PortalStateProperties.DESTINATION)) {
            return false;
        }
        PortalOrigin origin = state.getValue(PortalStateProperties.ORIGIN);
        PortalDestination destination = state.getValue(PortalStateProperties.DESTINATION);
        return origin == PortalOrigin.NETHER || destination == PortalDestination.NETHER;
    }

    @Unique
    private static boolean isBluePortal(BlockState state) {
        if (!state.hasProperty(PortalStateProperties.ORIGIN) || !state.hasProperty(PortalStateProperties.DESTINATION)) {
            return false;
        }
        PortalOrigin origin = state.getValue(PortalStateProperties.ORIGIN);
        PortalDestination destination = state.getValue(PortalStateProperties.DESTINATION);
        return origin == PortalOrigin.OVERWORLD && destination == PortalDestination.SPAWN;
    }
}
