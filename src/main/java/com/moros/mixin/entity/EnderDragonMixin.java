package com.moros.mixin.entity;

import com.moros.config.ModConfig;
import com.moros.core.world.WorldDeathData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
    @Unique
    private static final float BASE_MAX_HEALTH = 200.0F;
    @Unique
    private static final float ENTITY_MAX_HEALTH = 1024.0F;

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void matamoros$updateAttributes(CallbackInfo ci) {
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
        double targetArmor = Math.min((double) ModConfig.get().player.death.dragonMaxArmor, (double) (deaths * ModConfig.get().player.death.dragonArmorPerDeath));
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
}
