package com.moros.feature.farming.milk.projectile;

import com.moros.foundation.registry.ModEntities;
import com.moros.foundation.registry.ModItems;
import com.moros.foundation.registry.ModParticles;
import com.moros.feature.farming.milk.effect.MilkEffectHandler;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;

public class ThrownMilkBottle extends ThrowableItemProjectile implements ItemSupplier {
    public ThrownMilkBottle(EntityType<? extends ThrownMilkBottle> type, Level level) {
        super(type, level);
    }

    public ThrownMilkBottle(Level level, LivingEntity shooter) {
        super(ModEntities.THROWN_MILK_BOTTLE, shooter, level);
    }

    public ThrownMilkBottle(Level level, double x, double y, double z) {
        super(ModEntities.THROWN_MILK_BOTTLE, x, y, z, level);
    }

    @Override @NotNull
    protected Item getDefaultItem() {
        return ModItems.SPLASH_MILK_BOTTLE;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05D;
    }

    public boolean isLingering() {
        return this.getItem().is(ModItems.LINGERING_MILK_BOTTLE);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (this.level().isClientSide()) {
            return;
        }
        if (this.isLingering()) {
            this.makeLingeringCloud();
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 1.0F);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ModParticles.MILK_SPLASH, this.getX(), this.getY(), this.getZ(), 25, 0.5D, 0.5D, 0.5D, 0.1D);
            }
        } 
        else {
            this.applySplash();
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        this.discard();
    }

    private void makeLingeringCloud() {
        MilkAreaEffectCloud cloud = new MilkAreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
        if (this.getOwner() instanceof LivingEntity living) {
            cloud.setOwner(living);
        }
        cloud.setRadius(3.0F);
        cloud.setRadiusOnUse(-0.5F);
        cloud.setWaitTime(10);
        cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
        this.level().addFreshEntity(cloud);
    }

    private void applySplash() {
        AABB aabb = this.getBoundingBox().inflate(4.0D, 2.0D, 4.0D);
        List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, aabb);
        if (!list.isEmpty()) {
            for (LivingEntity living : list) {
                if (!living.isAffectedByPotions()) {
                    continue;
                }
                double distSq = this.distanceToSqr(living);
                if (distSq < 16.0D) {
                    MilkEffectHandler.removeLastEffect(living);
                }
            }
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ModParticles.MILK_SPLASH, this.getX(), this.getY(), this.getZ(), 50, 0.5D, 0.5D, 0.5D, 0.1D);
        }
    }
}
