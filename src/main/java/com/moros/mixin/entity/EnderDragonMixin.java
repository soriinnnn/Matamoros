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
        AttributeInstance armor = dragon.getAttribute(Attributes.ARMOR);
        if (armor == null) {
            return;
        }
        int targetArmor = Math.min(ModConfig.get().player.death.dragonMaxArmor, deaths * ModConfig.get().player.death.dragonArmorPerDeath);
        if (armor.getBaseValue() != targetArmor) {
            armor.setBaseValue(targetArmor);
        }
        
        AttributeInstance maxHealth = dragon.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        int extraDeaths = Math.max(0, deaths - ModConfig.get().player.death.dragonHealthStartDeaths);
        float targetMaxHealth = Math.min(ENTITY_MAX_HEALTH, BASE_MAX_HEALTH + (extraDeaths * ModConfig.get().player.death.dragonHealthPerDeath));
        if (maxHealth.getBaseValue() == targetMaxHealth) {
            return;
        }
        float oldMaxHealth = (float) maxHealth.getBaseValue();
        maxHealth.setBaseValue(targetMaxHealth);
        if (dragon.getHealth() >= oldMaxHealth) {
            dragon.setHealth(targetMaxHealth);
        }
        else if (targetMaxHealth > oldMaxHealth) {
            dragon.setHealth(dragon.getHealth() + (targetMaxHealth - oldMaxHealth));
        }
    }
}
