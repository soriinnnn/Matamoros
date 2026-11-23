package com.moros.mixin.block;

import com.moros.feature.farming.beehive.BeeDataCatchUpAccess;
import com.moros.feature.world.TimeHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.world.level.block.entity.BeehiveBlockEntity$BeeData")
public abstract class BeeDataMixin implements BeeDataCatchUpAccess {
    @Shadow
    private int ticksInHive;

    @Override
    public void matamoros$addTicks(int ticks) {
        this.ticksInHive = (int) Math.min((long) this.ticksInHive + ticks, TimeHelper.TICKS_PER_DAY);
    }
}
