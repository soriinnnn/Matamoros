package com.moros.mixin.world;

import com.moros.feature.world.chunk.ChunkTimeTracker;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ChunkAccess.class)
public abstract class ChunkAccessMixin implements ChunkTimeTracker {
    @Unique
    private long matamoros$lastTickTime = -1L;

    @Override
    public long matamoros$getLastTickTime() {
        return this.matamoros$lastTickTime;
    }

    @Override
    public void matamoros$setLastTickTime(long time) {
        this.matamoros$lastTickTime = time;
    }
}
