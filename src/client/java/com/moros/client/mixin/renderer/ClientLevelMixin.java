package com.moros.client.mixin.renderer;

import com.moros.client.feature.world.moon.MoonRendererHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin extends Level {
    protected ClientLevelMixin() {
        super(null, null, null, null, null, false, false, 0L, 0);
    }

    @Override
    public float getMoonBrightness() {
        if (dimension() != Level.OVERWORLD) {
            return DimensionType.MOON_BRIGHTNESS_PER_PHASE[this.dimensionType().moonPhase(this.dayTime())];
        }
        return MoonRendererHelper.getMoonData((ClientLevel) (Object) this).brightness();
    }
}
