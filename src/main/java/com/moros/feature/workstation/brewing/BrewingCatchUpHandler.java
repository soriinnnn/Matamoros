package com.moros.feature.workstation.brewing;

import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import com.moros.feature.world.chunk.ChunkTimeTracker;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public final class BrewingCatchUpHandler {
    private static final int[] BOTTLE_SLOTS = {0, 1, 2};
    public static final int INGREDIENT_SLOT = 3;
    public static final int FUEL_SLOT = 4;

    private BrewingCatchUpHandler() {}

    public static void onChunkTick(ServerLevel level, LevelChunk chunk) {
        long lastTick = ((ChunkTimeTracker) chunk).matamoros$getLastTickTime();
        if (lastTick <= 0 || !ModConfig.get().world.catchUp.brewing.enabled) {
            return;
        }
        long elapsedTicks = level.getGameTime() - lastTick;
        long minTicks = TimeHelper.secondsToTicks(ModConfig.get().world.catchUp.brewing.minSeconds);
        if (elapsedTicks < minTicks) {
            return;
        }
        long maxTicks = TimeHelper.daysToTicks(ModConfig.get().world.catchUp.brewing.maxDays);
        applyCatchUp(level, chunk, Math.min(elapsedTicks, maxTicks));
    }

    public static void onPlayerSleep(ServerLevel level, LevelChunk chunk, long sleepTime) {
        if (!ModConfig.get().world.catchUp.brewing.enabled) {
            return;
        }
        applyCatchUp(level, chunk, sleepTime);
    }

    private static void applyCatchUp(ServerLevel level, LevelChunk chunk, long elapsedTicks) {
        List<BrewingStandBlockEntity> stands = new ArrayList<>();
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (blockEntity instanceof BrewingStandBlockEntity stand) {
                stands.add(stand);
            }
        }
        for (BrewingStandBlockEntity stand : stands) {
            simulateBrewingStand(level, stand, elapsedTicks);
        }
    }

    private static void simulateBrewingStand(ServerLevel level, BrewingStandBlockEntity stand, long elapsedTicks) {
        BrewingCatchUpAccess access = (BrewingCatchUpAccess) stand;
        if (!access.matamoros$isBrewing() && !hasBrewingMaterials(stand, access)) {
            return;
        }
        BlockPos pos = stand.getBlockPos();
        long remaining = elapsedTicks;
        while (remaining > 0) {
            int skipped = access.matamoros$fastForward((int) Math.min(remaining - 1, Integer.MAX_VALUE));
            remaining -= skipped;
            int beforeBrewTime = access.matamoros$getBrewTime();
            BrewingStandBlockEntity.serverTick(level, pos, level.getBlockState(pos), stand);
            remaining--;
            if (beforeBrewTime == 0 && access.matamoros$getBrewTime() == 0) {
                break;
            }
        }
    }

    private static boolean hasBrewingMaterials(BrewingStandBlockEntity stand, BrewingCatchUpAccess access) {
        return hasIngredient(stand) && hasFuel(stand, access) && hasBottle(stand);
    }
    
    private static boolean hasIngredient(BrewingStandBlockEntity stand) {
        return !stand.getItem(INGREDIENT_SLOT).isEmpty();
    }
    
    private static boolean hasFuel(BrewingStandBlockEntity stand, BrewingCatchUpAccess access) {
        return access.matamoros$getFuel() > 0 || !stand.getItem(FUEL_SLOT).isEmpty();
    }

    private static boolean hasBottle(BrewingStandBlockEntity stand) {
        for (int slot : BOTTLE_SLOTS) {
            if (!stand.getItem(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
