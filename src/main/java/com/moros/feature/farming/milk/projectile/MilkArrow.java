package com.moros.feature.farming.milk.projectile;

import com.moros.foundation.registry.ModEntities;
import com.moros.foundation.registry.ModItems;
import com.moros.feature.farming.milk.effect.MilkEffectHandler;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MilkArrow extends Arrow {
    public MilkArrow(EntityType<? extends MilkArrow> type, Level level) {
        super(type, level);
    }

    public MilkArrow(Level level, double x, double y, double z, ItemStack pickupItemStack, @Nullable ItemStack weapon) {
        super(level, x, y, z, pickupItemStack, weapon);
    }

    public MilkArrow(Level level, LivingEntity shooter, ItemStack pickupItemStack, @Nullable ItemStack weapon) {
        super(level, shooter, pickupItemStack, weapon);
    }

    @Override @NotNull
    public EntityType<?> getType() {
        return ModEntities.MILK_ARROW;
    }

    @Override
    public int getColor() {
        return 0xFFFFFF;
    }

    @Override
    protected void doPostHurtEffects(LivingEntity livingEntity) {
        super.doPostHurtEffects(livingEntity);
        MilkEffectHandler.removeLastEffect(livingEntity);
    }

    @Override @NotNull
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.MILK_ARROW);
    }
}
