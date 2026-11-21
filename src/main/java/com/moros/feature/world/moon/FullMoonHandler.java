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
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;

public final class FullMoonHandler {
    private FullMoonHandler() {}

    public static void onSpawn(Monster monster, ServerLevel level) {
        if (TimeHelper.isDay(level.getDayTime()) || MoonSavedData.get(level).getCurrentPhase() != MoonPhaseType.FULL_MOON) {
            return;
        }
        applyMonsterBuff(monster);
    }

    private static void applyMonsterBuff(Monster monster) {
        if (!ModConfig.get().moon.fullMoon.buffHostileMobs) {
            return;
        }
        setAttributeValue(monster, Attributes.FOLLOW_RANGE, ModConfig.get().moon.fullMoon.hostileMobFollowRange);
        if (monster instanceof Creeper) {
            return;
        }
        monster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, MobEffectInstance.INFINITE_DURATION, 0, false, true, false));
    }

    private static void setAttributeValue(LivingEntity entity, Holder<Attribute> target, double value) {
        AttributeInstance attribute = entity.getAttribute(target);
        if (attribute == null) {
            return;
        }
        attribute.setBaseValue(value);
    }
}
