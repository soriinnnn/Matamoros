package com.moros.mixin.entity.projectile;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.feature.world.fishing.FishingHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin extends Projectile {
    @Shadow private int nibble;
    @Shadow private int timeUntilHooked;
    @Shadow private int timeUntilLured;
    @Shadow private float fishAngle;
    @Shadow @Final private int lureSpeed;
    @Shadow @Final private static EntityDataAccessor<Boolean> DATA_BITING;

    @Unique
    private Boolean matamoros$isWideOpenWater = null;

    protected FishingHookMixin(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    @WrapOperation(method = "retrieve", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean matamoros$retrieve$removeFishingXp(Level level, Entity entity, Operation<Boolean> original) {
        if (entity instanceof ExperienceOrb) {
            return false;
        }
        return original.call(level, entity);
    }

    @Inject(method = "catchingFish", at = @At("HEAD"), cancellable = true)
    private void matamoros$catchingFish(BlockPos pos, CallbackInfo ci) {
        ServerLevel serverLevel = (ServerLevel) this.level();
        if (this.nibble > 0) {
            matamoros$tickNibble();
        } 
        else if (this.timeUntilHooked > 0) {
            matamoros$tickHooked(serverLevel, matamoros$getFishingSpeed(serverLevel, pos));
        } 
        else if (this.timeUntilLured > 0) {
            matamoros$tickLured(serverLevel, matamoros$getFishingSpeed(serverLevel, pos));
        } 
        else {
            this.timeUntilLured = FishingHelper.getInitialWaitTicks(this.random, this.lureSpeed);
        }
        ci.cancel();
    }

    @Unique
    private int matamoros$getFishingSpeed(ServerLevel level, BlockPos pos) {
        if (this.matamoros$isWideOpenWater == null) {
            this.matamoros$isWideOpenWater = FishingHelper.isWideOpenWater(level, pos);
        }
        return FishingHelper.calculateFishingSpeed(level, pos, this.matamoros$isWideOpenWater, this.random);
    }

    @Unique
    private void matamoros$tickNibble() {
        this.nibble--;
        if (this.nibble > 0) {
            return;
        }
        this.timeUntilLured = 0;
        this.timeUntilHooked = 0;
        this.getEntityData().set(DATA_BITING, false);
    }

    @Unique
    private void matamoros$tickHooked(ServerLevel serverLevel, int hookSpeed) {
        this.timeUntilHooked -= hookSpeed;
        if (this.timeUntilHooked > 0) {
            matamoros$spawnApproachParticles(serverLevel);
            return;
        }
        matamoros$onBite(serverLevel);
    }
    
    @Unique
    private void matamoros$tickLured(ServerLevel serverLevel, int lureSpeed) {
        this.timeUntilLured -= lureSpeed;
        if (this.random.nextFloat() < matamoros$getSplashChance()) {
            matamoros$spawnLureSplash(serverLevel);
        }
        if (this.timeUntilLured > 0) {
            return;
        }
        this.fishAngle = Mth.nextFloat(this.random, 0.0F, 360.0F);
        this.timeUntilHooked = Mth.nextInt(this.random, 20, 80);
    }

    @Unique
    private void matamoros$spawnApproachParticles(ServerLevel serverLevel) {
        this.fishAngle += (float) this.random.triangle(0.0D, 9.188D);
        float angle = this.fishAngle * Mth.DEG_TO_RAD;
        float sin = Mth.sin(angle);
        float cos = Mth.cos(angle);

        double distance = this.timeUntilHooked * 0.1D;
        double x = this.getX() + sin * distance;
        double y = Mth.floor(this.getY()) + 1.0D;
        double z = this.getZ() + cos * distance;
        if (!matamoros$isWaterBelow(serverLevel, x, y, z)) {
            return;
        }
        
        if (this.random.nextFloat() < 0.15F) {
            serverLevel.sendParticles(ParticleTypes.BUBBLE, x, y - 0.1D, z, 1, sin, 0.1D, cos, 0.0D);
        }
        float dx = sin * 0.04F;
        float dz = cos * 0.04F;
        serverLevel.sendParticles(ParticleTypes.FISHING, x, y, z, 0, dz, 0.01D, -dx, 1.0D);
        serverLevel.sendParticles(ParticleTypes.FISHING, x, y, z, 0, -dz, 0.01D, dx, 1.0D);
    }

    @Unique
    private void matamoros$onBite(ServerLevel serverLevel) {
        this.playSound(SoundEvents.FISHING_BOBBER_SPLASH, 0.25F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);

        double y = this.getY() + 0.5D;
        float width = this.getBbWidth();
        int count = (int) (1.0F + width * 20.0F);
        
        serverLevel.sendParticles(ParticleTypes.BUBBLE, this.getX(), y, this.getZ(), count, width, 0.0D, width, 0.2D);
        serverLevel.sendParticles(ParticleTypes.FISHING, this.getX(), y, this.getZ(), count, width, 0.0D, width, 0.2D);
        
        this.nibble = Mth.nextInt(this.random, 20, 40);
        this.getEntityData().set(DATA_BITING, true);
    }

    @Unique
    private float matamoros$getSplashChance() {
        float chance = 0.15F;
        if (this.timeUntilLured < 20) {
            chance += (20 - this.timeUntilLured) * 0.05F;
        } 
        else if (this.timeUntilLured < 40) {
            chance += (40 - this.timeUntilLured) * 0.02F;
        } 
        else if (this.timeUntilLured < 60) {
            chance += (60 - this.timeUntilLured) * 0.01F;
        }
        return chance;
    }

    @Unique
    private void matamoros$spawnLureSplash(ServerLevel serverLevel) {
        float angle = Mth.nextFloat(this.random, 0.0F, 360.0F) * Mth.DEG_TO_RAD;
        float distance = Mth.nextFloat(this.random, 25.0F, 60.0F) * 0.1F;

        double x = this.getX() + Mth.sin(angle) * distance;
        double y = Mth.floor(this.getY()) + 1.0D;
        double z = this.getZ() + Mth.cos(angle) * distance;
        if (!matamoros$isWaterBelow(serverLevel, x, y, z)) {
            return;
        }
        
        serverLevel.sendParticles(ParticleTypes.SPLASH, x, y, z, 2 + this.random.nextInt(2), 0.1D, 0.0D, 0.1D, 0.0D);
    }

    @Unique
    private static boolean matamoros$isWaterBelow(Level level, double x, double y, double z) {
        return level.getBlockState(BlockPos.containing(x, y - 1.0, z)).is(Blocks.WATER);
    }
}
