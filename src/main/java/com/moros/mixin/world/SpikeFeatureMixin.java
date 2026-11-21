package com.moros.mixin.world;

import com.moros.foundation.registry.ModEntities;
import com.moros.feature.entity.monster.elemental.ObsidianElemental;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpikeFeature.class)
public abstract class SpikeFeatureMixin {
    @Unique
    private static final int[][] CARDINAL_OFFSETS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
    @Unique
    private static final int[][] DIAGONAL_OFFSETS = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};

    @Inject(method = "placeSpike", at = @At("TAIL"))
    private void matamoros$spawnSpikeObsidianElementals(ServerLevelAccessor level, RandomSource random, SpikeConfiguration config, SpikeFeature.EndSpike spike, CallbackInfo ci) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        int count = matamoros$rollElementalCount(random);
        if (count <= 0) {
            return;
        }
        for (BlockPos spawnPos : matamoros$findSpikeTopSpawnPositions(level, random, spike, count)) {
            ObsidianElemental elemental = ModEntities.OBSIDIAN_ELEMENTAL.create(level.getLevel());
            if (elemental == null) {
                continue;
            }
            Vec3 center = spawnPos.getBottomCenter();
            elemental.moveTo(center.x, center.y, center.z, random.nextFloat() * 360.0F, 0.0F);
            elemental.setPersistenceRequired();
            elemental.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.STRUCTURE, null);
            level.addFreshEntity(elemental);
        }
    }

    @Unique
    private static int matamoros$rollElementalCount(RandomSource random) {
        float roll = random.nextFloat();
        if (roll < 0.20F) {
            return 0;
        }
        if (roll < 0.35F) {
            return 2;
        }
        return 1;
    }

    @Unique
    private static List<BlockPos> matamoros$findSpikeTopSpawnPositions(ServerLevelAccessor level, RandomSource random, SpikeFeature.EndSpike spike, int count) {
        List<BlockPos> result = new ArrayList<>(count);
        int maxOffset = Math.min(spike.getRadius(), 3);
        int topY = spike.getHeight();
        
        for (int distance = maxOffset; distance >= 1; distance--) {
            if (result.size() >= count) {
                break;
            }
            List<BlockPos> candidates = new ArrayList<>();
            matamoros$collectValidOffsets(level, spike, topY, distance, CARDINAL_OFFSETS, candidates);
            matamoros$collectValidOffsets(level, spike, topY, distance, DIAGONAL_OFFSETS, candidates);
            while (!candidates.isEmpty() && result.size() < count) {
                result.add(candidates.remove(random.nextInt(candidates.size())));
            }
        }
        return result;
    }

    @Unique
    private static void matamoros$collectValidOffsets(ServerLevelAccessor level, SpikeFeature.EndSpike spike, int topY, int scale, int[][] offsets, List<BlockPos> out) {
        for (int[] offset : offsets) {
            BlockPos pos = new BlockPos(spike.getCenterX() + offset[0] * scale, topY, spike.getCenterZ() + offset[1] * scale);
            if (level.getBlockState(pos.below()).is(Blocks.OBSIDIAN) && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()) {
                out.add(pos);
            }
        }
    }
}
