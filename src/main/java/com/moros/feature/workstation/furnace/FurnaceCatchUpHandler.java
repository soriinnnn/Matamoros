package com.moros.feature.workstation.furnace;

import com.moros.config.ModConfig;
import com.moros.feature.workstation.furnace.heat.FurnaceHeatManager;
import com.moros.feature.workstation.furnace.tier.FurnaceTier;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.chunk.ChunkTimeTracker;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public final class FurnaceCatchUpHandler {
    private FurnaceCatchUpHandler() {}

    public static void onChunkTick(ServerLevel level, LevelChunk chunk) {
        long lastTick = ((ChunkTimeTracker) chunk).matamoros$getLastTickTime();
        if (lastTick <= 0 || !ModConfig.get().world.catchUp.furnace.enabled) {
            return;
        }
        long elapsedTicks = level.getGameTime() - lastTick;
        long minTicks = TimeHelper.secondsToTicks(ModConfig.get().world.catchUp.furnace.minSeconds);
        if (elapsedTicks < minTicks) {
            return;
        }
        long maxTicks = TimeHelper.daysToTicks(ModConfig.get().world.catchUp.furnace.maxDays);
        applyCatchUp(level, chunk, Math.min(elapsedTicks, maxTicks));
    }
    
    public static void onPlayerSleep(ServerLevel level, LevelChunk chunk, long sleepTime) {
        if (!ModConfig.get().world.catchUp.furnace.enabled) {
            return;
        }
        applyCatchUp(level, chunk, sleepTime);
    }

    private static void applyCatchUp(ServerLevel level, LevelChunk chunk, long elapsedTicks) {
        List<AbstractFurnaceBlockEntity> furnaces = new ArrayList<>();
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (blockEntity instanceof AbstractFurnaceBlockEntity furnace) {
                furnaces.add(furnace);
            }
        }
        for (AbstractFurnaceBlockEntity furnace : furnaces) {
            simulateFurnace(level, furnace, elapsedTicks);
        }
    }

    private static void simulateFurnace(ServerLevel level, AbstractFurnaceBlockEntity furnace, long elapsedTicks) {
        FurnaceCatchUpAccess access = (FurnaceCatchUpAccess) furnace;
        FurnaceTier tier = FurnaceTier.of(furnace.getBlockState().getBlock());
        if (!access.matamoros$isLit() && FurnaceHeatManager.getBurnDuration(tier, furnace.getItem(FurnaceHandler.INPUT_SLOT), furnace.getItem(FurnaceHandler.FUEL_SLOT)) <= 0) {
            return;
        }
        BlockPos pos = furnace.getBlockPos();
        long remaining = elapsedTicks;
        while (remaining > 0) {
            int skipped = access.matamoros$fastForward((int) Math.min(remaining - 1, Integer.MAX_VALUE));
            remaining -= skipped;
            FurnaceSnapshot before = FurnaceSnapshot.of(furnace, access);
            AbstractFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), furnace);
            remaining--;
            if (hasStalled(furnace, access, before)) {
                break;
            }
        }
    }

    private static boolean hasStalled(AbstractFurnaceBlockEntity furnace, FurnaceCatchUpAccess access, FurnaceSnapshot before) {
        if (access.matamoros$isLit()) {
            return false;
        }
        boolean unchangedState = FurnaceSnapshot.of(furnace, access).equals(before);
        boolean outOfMaterials = furnace.getItem(FurnaceHandler.INPUT_SLOT).isEmpty() || furnace.getItem(FurnaceHandler.FUEL_SLOT).isEmpty();
        return unchangedState || outOfMaterials;
    }
}
