package com.moros.mixin.entity.monster;

import com.moros.core.entity.ModEntities;
import com.moros.monster.arthropod.WoodSpider;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Spider.class)
public abstract class SpiderMixin {
    @Unique
    private static final int WOOD_SPIDER_REPLACE_CHANCE = 8;

    @Inject(method = "finalizeSpawn", at = @At("HEAD"), cancellable = true)
    private void matamoros$finalizeSpawn$woodSpider(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, SpawnGroupData spawnGroupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        if ((Object) this instanceof WoodSpider) {
            return;
        }
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) {
            return;
        }
        Spider spider = (Spider) (Object) this;
        if (WoodSpider.isNearLogs(level, spider.blockPosition()) && spider.getRandom().nextInt(WOOD_SPIDER_REPLACE_CHANCE) == 0) {
            ModEntities.WOOD_SPIDER.spawn(level.getLevel(), spider.blockPosition(), MobSpawnType.NATURAL);
            spider.discard();
            cir.setReturnValue(spawnGroupData);
        }
    }
}
