package com.moros.monster.undead;

import com.moros.core.entity.ModEntities;
import com.moros.core.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class BoneLord extends Longdead {
    private static final int XP_REWARD = 1000;
    private static final double MELEE_WEAPON_DISTANCE_SQR = 36.0;
    private static final double RANGED_WEAPON_DISTANCE_SQR = 81.0;
    private static final int HAMMER_SLOWNESS_TICKS = 100;
    private static final int HAMMER_SLOWNESS_AMPLIFIER = 2;
    private static final int SUMMON_BUFF_DURATION_TICKS = 600;
    private static final int SUMMON_VERTICAL_RANGE = 2;

    private static final String MELEE_WEAPON_TAG = "MeleeWeapon";
    private static final String RANGED_WEAPON_TAG = "RangedWeapon";
    private static final String SHOULD_SUMMON_ARMY_TAG = "ShouldSummonArmy";

    private ItemStack meleeWeapon;
    private ItemStack rangedWeapon;
    private boolean shouldSummonArmy = true;

    public BoneLord(EntityType<? extends Skeleton> entityType, Level level) {
        super(entityType, level);
        this.meleeWeapon = new ItemStack(this.getRandom().nextBoolean() ? ModItems.MITHRIL_SWORD : ModItems.MITHRIL_HAMMER);
        this.rangedWeapon = new ItemStack(Items.BOW);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.25F)
            .add(Attributes.ARMOR, 2.0)
            .add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.ATTACK_DAMAGE, 0.5);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new RestrictSunGoal(this));
        this.goalSelector.addGoal(3, new FleeSunGoal(this, 1.0));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new BoneLordTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.MITHRIL_HELMET));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.MITHRIL_CHESTPLATE));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.MITHRIL_LEGGINGS));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.MITHRIL_BOOTS));
    }

    @Override
    protected void populateDefaultEquipmentEnchantments(ServerLevelAccessor level, RandomSource random, DifficultyInstance difficulty) {
        super.populateDefaultEquipmentEnchantments(level, random, difficulty);
        this.setItemSlot(EquipmentSlot.MAINHAND, this.meleeWeapon);
        this.enchantSpawnedWeapon(level, random, difficulty);
        this.setItemSlot(EquipmentSlot.MAINHAND, this.rangedWeapon);
        this.enchantSpawnedWeapon(level, random, difficulty);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.getTarget();
        if (target != null) {
            this.updateWeaponForTarget(target);
        }
    }

    private void updateWeaponForTarget(LivingEntity target) {
        double distanceSqr = this.distanceToSqr(target);
        ItemStack desired = null;
        if (distanceSqr <= MELEE_WEAPON_DISTANCE_SQR) {
            desired = this.meleeWeapon;
        }
        else if (distanceSqr >= RANGED_WEAPON_DISTANCE_SQR || this.getMainHandItem().isEmpty()) {
            desired = this.rangedWeapon;
        }
        if (desired != null && !this.getMainHandItem().is(desired.getItem())) {
            if (this.isUsingItem()) {
                this.stopUsingItem();
            }
            this.setItemSlot(EquipmentSlot.MAINHAND, desired);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!super.doHurtTarget(target)) {
            return false;
        }
        if (target instanceof Player player && this.getMainHandItem().is(ModItems.MITHRIL_HAMMER)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, HAMMER_SLOWNESS_TICKS, HAMMER_SLOWNESS_AMPLIFIER));
        }
        return true;
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource damageSource) {
        this.dropExperience(damageSource.getEntity());
    }

    @Override
    protected int getBaseExperienceReward() {
        return XP_REWARD;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(SHOULD_SUMMON_ARMY_TAG, this.shouldSummonArmy);
        if (!this.meleeWeapon.isEmpty()) {
            tag.put(MELEE_WEAPON_TAG, this.meleeWeapon.save(this.registryAccess()));
        }
        if (!this.rangedWeapon.isEmpty()) {
            tag.put(RANGED_WEAPON_TAG, this.rangedWeapon.save(this.registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(SHOULD_SUMMON_ARMY_TAG, Tag.TAG_ANY_NUMERIC)) {
            this.shouldSummonArmy = tag.getBoolean(SHOULD_SUMMON_ARMY_TAG);
        }
        if (tag.contains(MELEE_WEAPON_TAG, Tag.TAG_COMPOUND)) {
            this.meleeWeapon = ItemStack.parseOptional(this.registryAccess(), tag.getCompound(MELEE_WEAPON_TAG));
        }
        if (tag.contains(RANGED_WEAPON_TAG, Tag.TAG_COMPOUND)) {
            this.rangedWeapon = ItemStack.parseOptional(this.registryAccess(), tag.getCompound(RANGED_WEAPON_TAG));
        }
    }

    private void summonArmy() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean summoned = false;
        for (BlockPos pos : this.findSummonPositions(serverLevel, this.blockPosition())) {
            Longdead minion = ModEntities.LONGDEAD.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
            if (minion != null) {
                minion.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, SUMMON_BUFF_DURATION_TICKS, 1, false, false));
                minion.addEffect(new MobEffectInstance(MobEffects.REGENERATION, SUMMON_BUFF_DURATION_TICKS, 1, false, false));
                minion.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, SUMMON_BUFF_DURATION_TICKS, 1, false, true));
                this.emitSummonParticles(serverLevel, minion.getX(), minion.getY() + 1.0, minion.getZ());
                summoned = true;
            }
        }
        if (summoned) {
            this.emitSummonParticles(serverLevel, this.getX(), this.getY() + 1.0, this.getZ());
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.EVOKER_PREPARE_SUMMON, this.getSoundSource(), 1.2F, 0.7F);
        }
    }

    private void emitSummonParticles(ServerLevel serverLevel, double x, double y, double z) {
        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 14, 0.35, 0.6, 0.35, 0.04);
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 8, 0.3, 0.5, 0.3, 0.02);
    }

    private List<BlockPos> findSummonPositions(ServerLevel level, BlockPos origin) {
        List<BlockPos> candidates = new ArrayList<>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos sidePos = origin.relative(direction);
            for (int y = -SUMMON_VERTICAL_RANGE; y <= SUMMON_VERTICAL_RANGE; y++) {
                BlockPos spawnPos = sidePos.offset(0, y, 0);
                if (level.getBlockState(spawnPos.below()).isCollisionShapeFullBlock(level, spawnPos.below()) && level.getBlockState(spawnPos).isAir() && level.getBlockState(spawnPos.above()).isAir()) {
                    candidates.add(spawnPos);
                    break;
                }
            }
        }
        return candidates;
    }

    private static final class BoneLordTargetGoal extends NearestAttackableTargetGoal<Player> {
        private final BoneLord boneLord;

        private BoneLordTargetGoal(BoneLord boneLord) {
            super(boneLord, Player.class, false);
            this.boneLord = boneLord;
        }

        @Override
        public void start() {
            if (this.boneLord.shouldSummonArmy) {
                this.boneLord.summonArmy();
                this.boneLord.shouldSummonArmy = false;
            }
            super.start();
        }
    }
}
