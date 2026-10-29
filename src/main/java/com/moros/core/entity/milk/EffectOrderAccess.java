package com.moros.core.entity.milk;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import org.jetbrains.annotations.Nullable;

public interface EffectOrderAccess {
    @Nullable
    Holder<MobEffect> matamoros$getLastEffect();
}
