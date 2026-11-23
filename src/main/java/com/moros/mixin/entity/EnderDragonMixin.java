package com.moros.mixin.entity;

import com.moros.config.ModConfig;
import com.moros.feature.player.death.WorldDeathData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
    @Unique
    private static final float BASE_MAX_HEALTH = 200.0F;
    @Unique
    private static final float ENTITY_MAX_HEALTH = 1024.0F;
    @Unique
    private static final int FIRST_KILL_XP = 10000;
    @Unique
    private static final int SUBSEQUENT_KILL_XP = 1000;

    @ModifyConstant(method = "tickDeath", constant = @Constant(intValue = 12000))
    private int matamoros$tickDeath$firstKillExperience(int constant) {
        return FIRST_KILL_XP;
    }

    @ModifyConstant(method = "tickDeath", constant = @Constant(intValue = 500))
    private int matamoros$tickDeath$subsequentKillExperience(int constant) {
        return SUBSEQUENT_KILL_XP;
    }

    @Inject(method = "tickDeath", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V"))
    private void matamoros$tickDeath$onDragonKilled(CallbackInfo ci) {
        markDragonKilled();
    }

    @Inject(method = "kill", at = @At("TAIL"))
    private void matamoros$kill$onDragonKilled(CallbackInfo ci) {
        markDragonKilled();
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void matamoros$aiStep$updateAttributes(CallbackInfo ci) {
        EnderDragon dragon = (EnderDragon) (Object) this;
        if (dragon.level().isClientSide() || !(dragon.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        int deaths = WorldDeathData.get(serverLevel).getDeaths();
        updateArmor(dragon, deaths);
        updateMaxHealth(dragon, deaths);
    }
    
    @Unique
    private void updateArmor(EnderDragon dragon, int deaths) {
        AttributeInstance armor = dragon.getAttribute(Attributes.ARMOR);
        if (armor == null) {
            return;
        }
        double targetArmor = Math.min(ModConfig.get().player.death.dragonMaxArmor, (double) (deaths * ModConfig.get().player.death.dragonArmorPerDeath));
        if (armor.getBaseValue() != targetArmor) {
            armor.setBaseValue(targetArmor);
        }
    }
    
    @Unique
    private void updateMaxHealth(EnderDragon dragon, int deaths) {
        AttributeInstance maxHealth = dragon.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        
        int extraDeaths = Math.max(0, deaths - ModConfig.get().player.death.dragonHealthScalingStartDeaths);
        double targetMaxHealth = Math.min(ENTITY_MAX_HEALTH, BASE_MAX_HEALTH + extraDeaths * ModConfig.get().player.death.dragonExtraHealthPerDeath);
        double currentMaxHealth = maxHealth.getBaseValue();
        if (currentMaxHealth == targetMaxHealth) {
            return;
        }
        maxHealth.setBaseValue(targetMaxHealth);
        
        float health = dragon.getHealth();
        if (health >= currentMaxHealth) {
            dragon.setHealth((float) targetMaxHealth);
        }
        else if (targetMaxHealth > currentMaxHealth) {
            dragon.setHealth(health + (float) (targetMaxHealth - currentMaxHealth));
        }
        else if (health > targetMaxHealth) {
            dragon.setHealth((float) targetMaxHealth);
        }
    }

    @Unique
    private void markDragonKilled() {
        EnderDragon dragon = (EnderDragon) (Object) this;
        if (dragon.level() instanceof ServerLevel serverLevel) {
            WorldDeathData.get(serverLevel).setDragonKilled(true);
        }
    }
}
