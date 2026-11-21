package com.moros.feature.entity.monster.undead;

import com.moros.foundation.registry.ModSounds;
import com.moros.feature.entity.monster.goal.BreakBlockGoal;
import com.moros.feature.entity.monster.goal.LookAtTargetGoal;
import com.moros.feature.entity.monster.goal.SeeThroughTargetGoal;
import com.moros.feature.entity.monster.goal.TargetAwareRandomStrollGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.NotNull;

public class Ghoul extends AbstractSilentZombie {
    private static final int OVERWORLD_MAX_SPAWN_Y = 40;
    private static final int SLOWNESS_DURATION_TICKS = 100;
    private static final int SLOWNESS_AMPLIFIER = 2;
    private static final int XP_REWARD = 50;

    public Ghoul(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createSilentZombieAttributes(3.0);
    }

    public static boolean checkGhoulSpawnRules(EntityType<Ghoul> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getLevel().dimension() == Level.OVERWORLD && pos.getY() >= OVERWORLD_MAX_SPAWN_Y) {
            return false;
        }
        return Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(1, new LookAtTargetGoal(this));
        this.goalSelector.addGoal(1, new BreakBlockGoal(this));
        this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new TargetAwareRandomStrollGoal(this, 1.0));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new SeeThroughTargetGoal<>(this, Player.class));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
        this.targetSelector.addGoal(4, new SeeThroughTargetGoal<>(this, Animal.class, target -> !(target instanceof Cat)));
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        return stack.is(ItemTags.MEAT);
    }

    @Override
    public boolean canPickUpLoot() {
        return true;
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
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOWNESS_DURATION_TICKS, SLOWNESS_AMPLIFIER), this);
        }
        return true;
    }

    @Override @NotNull
    protected SoundEvent getAmbientSound() {
        return ModSounds.GHOUL_AMBIENT;
    }

    @Override @NotNull
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GHOUL_HURT;
    }

    @Override @NotNull
    protected SoundEvent getDeathSound() {
        return ModSounds.GHOUL_DEATH;
    }
}
