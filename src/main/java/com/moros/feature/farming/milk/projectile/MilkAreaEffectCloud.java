package com.moros.feature.farming.milk.projectile;

import com.moros.foundation.registry.ModEntities;
import com.moros.foundation.registry.ModParticles;
import com.moros.feature.farming.milk.effect.MilkEffectHandler;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class MilkAreaEffectCloud extends AreaEffectCloud {
    private final Map<LivingEntity, Integer> victims = new HashMap<>();

    public MilkAreaEffectCloud(EntityType<? extends MilkAreaEffectCloud> type, Level level) {
        super(type, level);
        this.setParticle(ModParticles.MILK_EFFECT);
    }

    public MilkAreaEffectCloud(Level level, double x, double y, double z) {
        super(ModEntities.MILK_AREA_EFFECT_CLOUD, level);
        this.setPos(x, y, z);
        this.setParticle(ModParticles.MILK_EFFECT);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() || this.isWaiting()) {
            return;
        }
        float radius = this.getRadius();
        if (radius <= 0.0F) {
            return;
        }
        List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox());
        if (list.isEmpty()) {
            return;
        }
        for (LivingEntity living : list) {
            if (!living.isAffectedByPotions() || !living.isAlive()) {
                continue;
            }
            double dx = living.getX() - this.getX();
            double dz = living.getZ() - this.getZ();
            if (dx * dx + dz * dz > (double) (radius * radius)) {
                continue;
            }
            if (this.victims.containsKey(living)) {
                continue;
            }
            if (MilkEffectHandler.removeLastEffect(living)) {
                this.victims.put(living, this.tickCount + 20);
                if (this.getRadiusOnUse() != 0.0F) {
                    this.setRadius(this.getRadius() + this.getRadiusOnUse());
                }
                if (this.getDurationOnUse() != 0) {
                    this.setDuration(this.getDuration() + this.getDurationOnUse());
                }
            }
        }
        this.victims.entrySet().removeIf(entry -> this.tickCount >= entry.getValue());
    }
}
