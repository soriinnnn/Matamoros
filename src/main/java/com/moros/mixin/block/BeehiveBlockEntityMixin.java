package com.moros.mixin.block;

import com.moros.feature.farming.beehive.BeeDataCatchUpAccess;
import com.moros.feature.farming.beehive.BeehiveCatchUpAccess;
import java.util.List;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BeehiveBlockEntity.class)
public abstract class BeehiveBlockEntityMixin implements BeehiveCatchUpAccess {
    @Shadow @Final
    private List<?> stored;

    @Override
    public void matamoros$fastForward(int ticks) {
        for (Object bee : this.stored) {
            ((BeeDataCatchUpAccess) bee).matamoros$addTicks(ticks);
        }
    }
}
