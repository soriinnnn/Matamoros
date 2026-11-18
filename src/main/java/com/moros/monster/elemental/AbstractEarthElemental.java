package com.moros.monster.elemental;

import com.moros.core.tag.CommonTags;
import com.moros.mining.requirement.HarvestLevel;
import com.moros.mining.requirement.ToolRequirementHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractEarthElemental extends Monster {
    private static final double BASE_KNOCKBACK_RESISTANCE = 0.6;
    private static final double HARD_KNOCKBACK_RESISTANCE = 0.8;
    private static final double BASE_ARMOR = 12.0;
    private static final double HARD_ARMOR = 16.0;

    private final int xpReward;
    private final HarvestLevel harvestLevel;

    protected AbstractEarthElemental(EntityType<? extends AbstractEarthElemental> entityType, Level level, HarvestLevel harvestLevel, int xpReward) {
        super(entityType, level);
        this.xpReward = xpReward;
        this.harvestLevel = harvestLevel;
        boolean hard = harvestLevel.getLevel() >= HarvestLevel.IRON.getLevel();
        this.setAttributeBase(Attributes.KNOCKBACK_RESISTANCE, hard ? HARD_KNOCKBACK_RESISTANCE : BASE_KNOCKBACK_RESISTANCE);
        this.setAttributeBase(Attributes.ARMOR, hard ? HARD_ARMOR : BASE_ARMOR);
    }

    private void setAttributeBase(Holder<Attribute> attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.FOLLOW_RANGE, 35.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.ATTACK_DAMAGE, 12.0)
            .add(Attributes.ARMOR, BASE_ARMOR)
            .add(Attributes.MAX_HEALTH, 30.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, BASE_KNOCKBACK_RESISTANCE);
    }

    public static <T extends AbstractEarthElemental> boolean checkUndergroundOverworldSpawnRules(EntityType<T> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getLevel().dimension() == Level.OVERWORLD && pos.getY() >= level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ())) {
            return false;
        }
        return Monster.checkMonsterSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.canBeHurtBy(source)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected int getBaseExperienceReward() {
        return this.xpReward;
    }

    @Override @NotNull
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override @NotNull
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.15F, 1.0F);
    }

    private boolean canBeHurtBy(DamageSource source) {
        if (source.isCreativePlayer()) {
            return true;
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypes.FALL) || source.is(DamageTypes.LIGHTNING_BOLT)) {
            return true;
        }
        if (!(source.getDirectEntity() instanceof Player player)) {
            return false;
        }
        ItemStack weapon = player.getMainHandItem();
        if (!weapon.is(CommonTags.Items.PICKAXES) && !weapon.is(CommonTags.Items.HAMMERS)) {
            return false;
        }
        HarvestLevel toolHarvest = ToolRequirementHandler.getItemHarvestLevel(weapon);
        return toolHarvest.canHarvest(this.harvestLevel);
    }
}
