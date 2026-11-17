package com.moros.monster.arthropod;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class WoodSpider extends Spider {
    private static final int LOG_SEARCH_RADIUS = 3;
    private static final int LOG_SEARCH_HEIGHT = 2;
    private static final int POISON_DURATION_TICKS = 100;
    private static final int XP_REWARD = 10;

    public WoodSpider(EntityType<? extends Spider> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes()
            .add(Attributes.MAX_HEALTH, 8.0)
            .add(Attributes.ATTACK_DAMAGE, 1.0);
    }

    public static boolean isNearLogs(LevelReader level, BlockPos pos) {
        for (BlockPos checkPos : BlockPos.betweenClosed(pos.offset(-LOG_SEARCH_RADIUS, 0, -LOG_SEARCH_RADIUS), pos.offset(LOG_SEARCH_RADIUS, LOG_SEARCH_HEIGHT, LOG_SEARCH_RADIUS))) {
            if (level.getBlockState(checkPos).is(BlockTags.LOGS)) {
                return true;
            }
        }
        return false;
    }

    public static boolean checkWoodSpiderSpawnRules(EntityType<WoodSpider> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!isNearLogs(level, pos)) {
            return false;
        }
        return Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!super.doHurtTarget(target)) {
            return false;
        }
        if (target instanceof Player player) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_DURATION_TICKS, 0), this);
        }
        return true;
    }

    @Override @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        return spawnGroupData;
    }

    @Override
    protected int getBaseExperienceReward() {
        return XP_REWARD;
    }
}
