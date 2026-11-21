package com.moros.feature.world.dimension.portal;

import com.moros.feature.world.dimension.ModDimensions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public enum PortalOrigin implements StringRepresentable {
    OVERWORLD("overworld"),
    UNDERWORLD("underworld"),
    NETHER("nether");

    private final String serializedName;

    PortalOrigin(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override @NotNull
    public String getSerializedName() {
        return this.serializedName;
    }

    public static ResourceKey<Level> getDimension(PortalOrigin origin) {
        if (origin == PortalOrigin.OVERWORLD) {
            return Level.OVERWORLD;
        }
        if (origin == PortalOrigin.UNDERWORLD) {
            return ModDimensions.UNDERWORLD_LEVEL;
        }
        if (origin == PortalOrigin.NETHER) {
            return Level.NETHER;
        }
        return Level.OVERWORLD;
    }

    public static PortalOrigin getOrigin(Level level) {
        ResourceKey<Level> dimension = level.dimension();
        if (dimension == Level.OVERWORLD) {
            return PortalOrigin.OVERWORLD;
        }
        if (dimension == ModDimensions.UNDERWORLD_LEVEL) {
            return PortalOrigin.UNDERWORLD;
        }
        if (dimension == Level.NETHER) {
            return PortalOrigin.NETHER;
        }
        return PortalOrigin.OVERWORLD;
    }
}
