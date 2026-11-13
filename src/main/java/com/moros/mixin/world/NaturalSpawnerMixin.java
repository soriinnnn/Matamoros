package com.moros.mixin.world;

import com.moros.world.moon.BlueMoonHandler;
import com.moros.world.moon.HaloMoonHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    @Inject(method = "mobsAt", at = @At("HEAD"), cancellable = true)
    private static void matamoros$mobsAt$moonPhaseControl(ServerLevel level, StructureManager structureManager, ChunkGenerator chunkGenerator, MobCategory mobCategory, BlockPos pos, Holder<Biome> biome, CallbackInfoReturnable<WeightedRandomList<MobSpawnSettings.SpawnerData>> cir) {
        if (BlueMoonHandler.shouldSuppressMonsters(level, mobCategory)) {
            cir.setReturnValue(WeightedRandomList.create());
            return;
        }
        if (HaloMoonHandler.shouldReplaceWithSlimes(level, mobCategory, pos)) {
            cir.setReturnValue(WeightedRandomList.create(new MobSpawnSettings.SpawnerData(EntityType.SLIME, 100, 1, 4)));
        }
    }
}
