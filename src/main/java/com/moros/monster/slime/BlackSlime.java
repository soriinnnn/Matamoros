package com.moros.monster.slime;

import com.moros.core.item.ModItems;
import com.moros.core.tag.ModTags;
import com.moros.monster.util.MobDamageHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlackSlime extends Slime {
    private static final int[] XP_REWARD = {10, 25, 50};
    private static final float CORROSION_DAMAGE_RATIO = 0.05F;
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    public BlackSlime(EntityType<? extends Slime> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes();
    }

    public static boolean checkBlackSlimeSpawnRules(EntityType<BlackSlime> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
    }

    public static boolean isCorrodible(ItemStack stack) {
        return !stack.isEmpty() && stack.isDamageableItem() && !stack.is(ModTags.Items.CORROSION_IMMUNE);
    }

    @Override @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        double roll = this.random.nextDouble();
        int size = roll < 0.16 ? 1 : (roll < 0.5 ? 2 : 4);
        this.setSize(size, true);
        return data;
    }

    @Override @NotNull
    protected ParticleOptions getParticleType() {
        return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ModItems.BLACK_SLIME_BALL));
    }

    @Override
    protected boolean isDealsDamage() {
        return this.isEffectiveAi();
    }

    @Override
    protected boolean shouldDropLoot() {
        return this.isTiny();
    }

    @Override
    protected int getBaseExperienceReward() {
        int size = this.getSize();
        if (size <= 1) {
            return XP_REWARD[0];
        }
        if (size == 2) {
            return XP_REWARD[1];
        }
        return XP_REWARD[2];
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.ARROW)) {
            return super.hurt(source, 0.0F);
        }
        tryApplyCorrosionWeapon(source);
        if (MobDamageHelper.isImmuneToNonEnchantedAttack(source)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void dealDamage(LivingEntity target) {
        if (!this.isAlive() || !this.hasLineOfSight(target) || !this.isWithinMeleeAttackRange(target)) {
            return;
        }
        DamageSource damageSource = this.damageSources().mobAttack(this);
        if (!target.hurt(damageSource, this.getAttackDamage())) {
            return;
        }
        this.playSound(SoundEvents.SLIME_ATTACK, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        if (this.level() instanceof ServerLevel serverLevel) {
            EnchantmentHelper.doPostAttackEffects(serverLevel, target, damageSource);
        }
        this.tryApplyCorrosionArmor(target);
    }

    @Override
    public boolean canPickUpLoot() {
        return true;
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        return isCorrodible(stack);
    }

    @Override
    public boolean wantsToPickUp(ItemStack stack) {
        return isCorrodible(stack);
    }

    @Override
    protected void pickUpItem(ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (!isCorrodible(stack)) {
            return;
        }
        this.onItemPickup(itemEntity);
        this.take(itemEntity, stack.getCount());
        itemEntity.discard();
        this.level().playSound(null, this.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
    }

    private void tryApplyCorrosionWeapon(DamageSource source) {
        Entity entity = source.getEntity();
        if (!(entity instanceof LivingEntity livingEntity) || source.getDirectEntity() != entity) {
            return;
        }
        ItemStack weapon = livingEntity.getMainHandItem();
        if (isCorrodible(weapon)) {
            this.corrodeStack(weapon, livingEntity, EquipmentSlot.MAINHAND);
        }
    }

    private void tryApplyCorrosionArmor(LivingEntity target) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = target.getItemBySlot(slot);
            if (isCorrodible(armor)) {
                this.corrodeStack(armor, target, slot);
            }
        }
    }

    private void corrodeStack(ItemStack stack, LivingEntity owner, EquipmentSlot slot) {
        int damage = Math.max(1, (int) (stack.getMaxDamage() * CORROSION_DAMAGE_RATIO));
        this.playSound(SoundEvents.LAVA_EXTINGUISH, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        stack.hurtAndBreak(damage, owner, slot);
    }
}
