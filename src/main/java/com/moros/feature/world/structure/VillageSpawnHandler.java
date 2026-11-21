package com.moros.feature.world.structure;

import com.moros.config.ModConfig;
import com.moros.config.WorldConfig;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;

public final class VillageSpawnHandler {
    private VillageSpawnHandler() {}

    public static boolean shouldBlockStructureEntity(ServerLevelAccessor levelAccessor, Entity entity) {
        WorldConfig.Villages config = ModConfig.get().world.villages;
        if (entity instanceof Villager && config.disableStructureVillagers) {
            return true;
        }
        if (entity instanceof IronGolem && config.disableVillageGolems) {
            return isInsideVillage(levelAccessor, entity);
        }
        return false;
    }

    private static boolean isInsideVillage(ServerLevelAccessor levelAccessor, Entity entity) {
        StructureManager structureManager = getStructureManager(levelAccessor);
        return structureManager.getStructureWithPieceAt(entity.blockPosition(), StructureTags.VILLAGE).isValid();
    }

    private static StructureManager getStructureManager(ServerLevelAccessor levelAccessor) {
        if (levelAccessor instanceof WorldGenRegion region) {
            return levelAccessor.getLevel().structureManager().forWorldGenRegion(region);
        }
        return levelAccessor.getLevel().structureManager();
    }
}
