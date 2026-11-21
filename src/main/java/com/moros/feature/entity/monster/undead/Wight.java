package com.moros.feature.entity.monster.undead;

import com.moros.foundation.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.NotNull;

public class Wight extends AbstractSilentZombie {
    private static final int OVERWORLD_MAX_SPAWN_Y = 0;
    private static final int XP_REWARD = 50;
    private static final int XP_DRAIN = 50;

    public Wight(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createSilentZombieAttributes(2.0);
    }

    public static boolean checkWightSpawnRules(EntityType<Wight> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getLevel().dimension() == Level.OVERWORLD && pos.getY() >= OVERWORLD_MAX_SPAWN_Y) {
            return false;
        }
        return Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected int getBaseExperienceReward() {
        return XP_REWARD;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!super.doHurtTarget(target)) {
            return false;
        }
        if (target instanceof Player player) {
            player.giveExperiencePoints(-XP_DRAIN);
            this.level().playSound(null, this.blockPosition(), SoundEvents.PLAYER_BREATH, SoundSource.HOSTILE, 1.0F, 1.0F + this.random.nextFloat() * 0.3F);
        }
        return true;
    }

    @Override @NotNull
    protected SoundEvent getAmbientSound() {
        return ModSounds.WIGHT_AMBIENT;
    }

    @Override @NotNull
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.WIGHT_HURT;
    }

    @Override @NotNull
    protected SoundEvent getDeathSound() {
        return ModSounds.WIGHT_DEATH;
    }
}
