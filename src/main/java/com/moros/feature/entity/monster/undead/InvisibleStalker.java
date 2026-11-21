package com.moros.feature.entity.monster.undead;

import com.moros.foundation.registry.ModSounds;
import com.moros.feature.entity.monster.goal.BreakTorchGoal;
import com.moros.feature.entity.monster.goal.MoveToTorchGoal;
import com.moros.feature.entity.monster.goal.TorchSensorGoal;
import com.moros.feature.entity.monster.util.MobDamageHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

public class InvisibleStalker extends AbstractSilentZombie {
    private static final int OVERWORLD_MAX_SPAWN_Y = 0;
    private static final int BLINDNESS_DURATION_TICKS = 100;
    private static final int XP_REWARD = 50;

    public InvisibleStalker(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createSilentZombieAttributes(0.5);
    }

    public static boolean checkInvisibleStalkerSpawnRules(EntityType<InvisibleStalker> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getLevel().dimension() == Level.OVERWORLD && pos.getY() >= OVERWORLD_MAX_SPAWN_Y) {
            return false;
        }
        if (level.getMaxLocalRawBrightness(pos) > 0) {
            return false;
        }
        return Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected void addBehaviourGoals() {
        super.addBehaviourGoals();
        TorchSensorGoal torchSensor = new TorchSensorGoal(this);
        this.goalSelector.addGoal(0, torchSensor);
        this.goalSelector.addGoal(1, new BreakTorchGoal(this, torchSensor));
        this.goalSelector.addGoal(3, new MoveToTorchGoal(this, torchSensor));
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return MobDamageHelper.isImmuneToNonEnchantedAttack(source) || super.isInvulnerableTo(source);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!super.doHurtTarget(target)) {
            return false;
        }
        if (target instanceof Player player) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_DURATION_TICKS, 0), this);
        }
        return true;
    }

    @Override
    protected int getBaseExperienceReward() {
        return XP_REWARD;
    }

    @Override @NotNull
    protected SoundEvent getAmbientSound() {
        return ModSounds.INVISIBLE_STALKER_AMBIENT;
    }

    @Override @NotNull
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.INVISIBLE_STALKER_HURT;
    }

    @Override @NotNull
    protected SoundEvent getDeathSound() {
        return ModSounds.INVISIBLE_STALKER_DEATH;
    }
}
