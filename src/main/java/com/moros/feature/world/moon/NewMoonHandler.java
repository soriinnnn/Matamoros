package com.moros.feature.world.moon;

import com.moros.config.ModConfig;
import com.moros.feature.world.TimeHelper;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;

public final class NewMoonHandler {
    private NewMoonHandler() {}

    public static void onSpawn(Monster monster, ServerLevel level) {
        if (TimeHelper.isDay(level.getDayTime()) || MoonSavedData.get(level).getCurrentPhase() != MoonPhaseType.NEW_MOON) {
            return;
        }
        applyMonsterDebuff(monster);
    }

    private static void applyMonsterDebuff(Monster monster) {
        if (!ModConfig.get().moon.newMoon.debuffHostileMobs) {
            return;
        }
        setAttributeValue(monster, Attributes.FOLLOW_RANGE, ModConfig.get().moon.newMoon.hostileMobFollowRange);
        monster.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, MobEffectInstance.INFINITE_DURATION, 0, false, true, false));
        monster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, MobEffectInstance.INFINITE_DURATION, 1, false, true, false));
    }

    private static void setAttributeValue(LivingEntity entity, Holder<Attribute> target, double value) {
        AttributeInstance attribute = entity.getAttribute(target);
        if (attribute == null) {
            return;
        }
        attribute.setBaseValue(value);
    }
}
