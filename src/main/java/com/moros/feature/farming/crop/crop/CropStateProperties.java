package com.moros.feature.farming.crop.crop;

import net.minecraft.world.level.block.state.properties.BooleanProperty;

public final class CropStateProperties {
    public static final BooleanProperty BLIGHTED = BooleanProperty.create("crop_illness");

    private CropStateProperties() {}
}
