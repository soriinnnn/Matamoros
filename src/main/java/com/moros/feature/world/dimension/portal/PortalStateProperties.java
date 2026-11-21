package com.moros.feature.world.dimension.portal;

import net.minecraft.world.level.block.state.properties.EnumProperty;

public final class PortalStateProperties {
    public static final EnumProperty<PortalOrigin> ORIGIN = EnumProperty.create("origin", PortalOrigin.class);
    public static final EnumProperty<PortalDestination> DESTINATION = EnumProperty.create("destination", PortalDestination.class);

    private PortalStateProperties() {}
}
