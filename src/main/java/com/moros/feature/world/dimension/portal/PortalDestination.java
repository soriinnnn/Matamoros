package com.moros.feature.world.dimension.portal;

import com.moros.config.ModConfig;
import com.moros.feature.world.dimension.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public enum PortalDestination implements StringRepresentable {
    SPAWN("spawn"),
    OVERWORLD("overworld"),
    UNDERWORLD("underworld"),
    NETHER("nether");

    private final String serializedName;

    PortalDestination(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override @NotNull
    public String getSerializedName() {
        return this.serializedName;
    }
    
    public static ResourceKey<Level> getDimension(PortalDestination destination) {
        if (destination == PortalDestination.OVERWORLD) {
            return Level.OVERWORLD;
        }
        if (destination == PortalDestination.UNDERWORLD) {
            return ModDimensions.UNDERWORLD_LEVEL;
        }
        if (destination == PortalDestination.NETHER) {
            return Level.NETHER;
        }
        return Level.OVERWORLD;
    }
    
    public static PortalDestination getReturnDestination(PortalOrigin origin) {
        if (origin == PortalOrigin.OVERWORLD) {
            return PortalDestination.OVERWORLD;
        }
        if (origin == PortalOrigin.UNDERWORLD) {
            return PortalDestination.UNDERWORLD;
        }
        if (origin == PortalOrigin.NETHER) {
            return PortalDestination.NETHER;
        }
        return PortalDestination.OVERWORLD;
    }

    public static PortalDestination getDestination(Level level, BlockPos blockPos) {
        if (blockPos == null) {
            return PortalDestination.NETHER;
        }
        ResourceKey<Level> dimension = level.dimension();
        if (dimension == Level.OVERWORLD) {
            return blockPos.getY() <= ModConfig.get().world.portals.overworldMaxY ? PortalDestination.UNDERWORLD : PortalDestination.SPAWN;
        }
        if (dimension == ModDimensions.UNDERWORLD_LEVEL) {
            return blockPos.getY() <= ModConfig.get().world.portals.underworldMaxY ? PortalDestination.NETHER : PortalDestination.OVERWORLD;
        }
        if (dimension == Level.NETHER) {
            return PortalDestination.UNDERWORLD;
        }
        return PortalDestination.NETHER;
    }
}
