package com.moros.feature.world.structure;

import com.moros.config.ModConfig;
import com.moros.config.WorldConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;

public final class StructureRestrictionHandler {
    private StructureRestrictionHandler() {}

    public static boolean shouldRestrictStrongholds(Holder<StructureSet> structureSet) {
        return ModConfig.get().world.structures.restrictStrongholds && structureSet != null && structureSet.is(BuiltinStructureSets.STRONGHOLDS);
    }

    public static int getStrongholdRingDistance(Holder<StructureSet> structureSet, int fallback) {
        return shouldRestrictStrongholds(structureSet) ? ModConfig.get().world.structures.strongholdRingDistance : fallback;
    }

    public static int getStrongholdRingSpread(Holder<StructureSet> structureSet, int fallback) {
        return shouldRestrictStrongholds(structureSet) ? ModConfig.get().world.structures.strongholdRingSpread : fallback;
    }

    public static int getStrongholdRingCount(Holder<StructureSet> structureSet, int fallback) {
        return shouldRestrictStrongholds(structureSet) ? ModConfig.get().world.structures.strongholdRingCount : fallback;
    }

    public static List<ChunkPos> filterStrongholdRingPositions(Holder<StructureSet> structureSet, List<ChunkPos> positions) {
        if (!shouldRestrictStrongholds(structureSet) || positions == null || positions.isEmpty()) {
            return positions;
        }
        int minCoordinate = ModConfig.get().world.structures.strongholdMinCoordinate;
        List<ChunkPos> filtered = new ArrayList<>(positions.size());
        for (ChunkPos chunkPos : positions) {
            if (!isWithinMinCoordinate(chunkPos, minCoordinate)) {
                filtered.add(chunkPos);
            }
        }
        return filtered;
    }

    public static boolean isBlockedAt(Holder<Structure> structure, ChunkPos chunkPos) {
        if (structure == null || chunkPos == null) {
            return false;
        }
        WorldConfig.Structures config = ModConfig.get().world.structures;
        if (config.restrictStrongholds && isStronghold(structure)) {
            return isWithinMinCoordinate(chunkPos, config.strongholdMinCoordinate);
        }
        if (config.restrictVillages && isRestrictedSettlement(structure)) {
            return isWithinMinCoordinate(chunkPos, config.villageMinCoordinate);
        }
        return false;
    }

    public static boolean isWithinMinCoordinate(ChunkPos chunkPos, int minCoordinate) {
        return isWithinMinCoordinate(chunkPos.getMiddleBlockX(), chunkPos.getMiddleBlockZ(), minCoordinate);
    }

    public static boolean isWithinMinCoordinate(int blockX, int blockZ, int minCoordinate) {
        return minCoordinate > 0 && Math.abs(blockX) < minCoordinate && Math.abs(blockZ) < minCoordinate;
    }
    
    private static boolean isStronghold(Holder<Structure> structure) {
        return structure.is(BuiltinStructures.STRONGHOLD) || structure.is(StructureTags.EYE_OF_ENDER_LOCATED) || keyPathMatches(structure, "stronghold");
    }

    private static boolean isRestrictedSettlement(Holder<Structure> structure) {
        return structure.is(StructureTags.VILLAGE) || structure.is(BuiltinStructures.PILLAGER_OUTPOST) || keyPathMatches(structure, "village", "pillager_outpost");
    }

    private static boolean keyPathMatches(Holder<Structure> structure, String... tokens) {
        return structure.unwrapKey()
            .map(key -> {
                String path = key.location().getPath().toLowerCase(Locale.ROOT);
                for (String token : tokens) {
                    if (path.contains(token)) {
                        return true;
                    }
                }
                return false;
            })
            .orElse(false);
    }
}
