package com.moros.feature.farming.milk.item;

import com.moros.feature.farming.milk.projectile.MilkArrow;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MilkArrowItem extends ArrowItem {
    public MilkArrowItem(Properties properties) {
        super(properties.stacksTo(64));
    }

    @Override @NotNull
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        return new MilkArrow(level, shooter, ammo.copyWithCount(1), weapon);
    }

    @Override @NotNull
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        MilkArrow arrow = new MilkArrow(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null);
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }
}
