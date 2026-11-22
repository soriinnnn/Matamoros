package com.moros.mixin.world;

import com.moros.feature.world.chunk.ChunkTimeTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkSerializer.class)
public abstract class ChunkSerializerMixin {
    @Inject(method = "write", at = @At("RETURN"))
    private static void matamoros$write(ServerLevel level, ChunkAccess chunk, CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag tag = cir.getReturnValue();
        if (tag == null) {
            return;
        }
        long lastTick = ((ChunkTimeTracker) chunk).matamoros$getLastTickTime();
        tag.putLong("matamoros:last_tick", lastTick > 0 ? lastTick : level.getGameTime());
    }

    @Inject(method = "read", at = @At("RETURN"))
    private static void matamoros$read(ServerLevel level, PoiManager poiManager, RegionStorageInfo regionStorageInfo, ChunkPos chunkPos, CompoundTag tag, CallbackInfoReturnable<ProtoChunk> cir) {
        ProtoChunk protoChunk = cir.getReturnValue();
        if (protoChunk == null || tag == null) {
            return;
        }
        if (tag.contains("matamoros:last_tick", Tag.TAG_ANY_NUMERIC)) {
            ((ChunkTimeTracker) protoChunk).matamoros$setLastTickTime(tag.getLong("matamoros:last_tick"));
        }
        else if (tag.contains("LastUpdate", Tag.TAG_ANY_NUMERIC)) {
            ((ChunkTimeTracker) protoChunk).matamoros$setLastTickTime(tag.getLong("LastUpdate"));
        }
    }
}
